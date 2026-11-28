package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.Params;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
import cn.scuec.icpc.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class MemberFlowService {

    private final MemberRepository memberRepo;
    private final MembershipApplicationRepository appRepo;
    private final DepartmentRepository deptRepo;
    private final SemesterRegistrationRepository regRepo;
    private final AttendanceRepository attendanceRepo;
    private final TrainingTaskRepository taskRepo;
    private final TrainingCheckinRepository checkinRepo;
    private final PositionAppointmentRepository appointmentRepo;
    private final NotifyService notify;

    @Transactional
    public Map<String, Object> reviewApplication(Long id, Map<String, Object> body) {
        MembershipApplication app = appRepo.findById(id)
                .orElseThrow(() -> new BusinessException("入会申请不存在"));
        if (!"SUBMITTED".equals(app.getStatus()) && !"INTERVIEW".equals(app.getStatus())) {
            throw new BusinessException("该申请已审核，不能重复处理");
        }
        String decision = Params.str(body, "decision", "APPROVED");
        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            throw new BusinessException("审核结论只能是 APPROVED 或 REJECTED");
        }
        if ("APPROVED".equals(decision) && memberRepo.existsByStudentNo(app.getStudentNo())) {
            throw new BusinessException("该学号已存在会员档案，请核对");
        }
        app.setStatus(decision);
        app.setInterviewScore(Params.integer(body, "interviewScore"));
        app.setInterviewNote(Params.str(body, "interviewNote"));
        app.setResultNote(Params.str(body, "resultNote"));
        app.setReviewer(UserContext.get() == null ? "system" : UserContext.get().getRealName());
        app.setReviewedAt(LocalDateTime.now());
        Member member = null;
        if ("APPROVED".equals(decision)) {
            member = new Member();
            member.setStudentNo(app.getStudentNo());
            member.setName(app.getApplicantName());
            member.setGender(app.getGender());
            member.setGrade(app.getGrade());
            member.setMajor(app.getMajor());
            member.setPhone(app.getPhone());
            member.setEmail(app.getEmail());
            member.setSkills(app.getExperience());
            boolean competition = "COMPETITION".equalsIgnoreCase(app.getDirection());
            member.setMemberType(competition ? "OBSERVER" : "MEMBER");
            member.setStatus("ACTIVE");
            member.setAssessmentStatus("PENDING");
            member.setJoinDate(LocalDate.now());
            member.setNote(competition ? "竞赛方向：观察考核期，考核通过后转正式会员" : "综合管理方向：入会即正式会员");
            memberRepo.save(member);
            app.setCreatedMemberId(member.getId());
            notify.send(member.getId(), member.getName(), "入会申请已通过",
                    "欢迎加入 ICPC 协会！你的会员类型为 " + memberTypeLabel(member.getMemberType())
                            + "，请按培养计划完成训练。", "MEMBER", "APPLICATION", app.getId());
        }
        appRepo.save(app);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("application", app);
        out.put("member", member);
        return out;
    }

    private String memberTypeLabel(String type) {
        return switch (type) {
            case "MEMBER" -> "正式会员";
            case "LAB_MEMBER" -> "竞赛实验室成员";
            default -> "观察会员";
        };
    }

    @Transactional
    public Member transfer(Long memberId, Map<String, Object> body) {
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        Long deptId = Params.reqLng(body, "departmentId", "目标部门");
        Department dept = deptRepo.findById(deptId).orElseThrow(() -> new BusinessException("目标部门不存在"));
        member.setDepartmentId(deptId);
        memberRepo.save(member);

        PositionAppointment pa = new PositionAppointment();
        pa.setMemberId(memberId);
        pa.setPosition("部门成员");
        pa.setDepartmentId(deptId);
        pa.setStartDate(LocalDate.now());
        pa.setApprovedBy(UserContext.get() == null ? "system" : UserContext.get().getRealName());
        pa.setNote("转部/调部：" + Params.str(body, "reason", "组织调整"));
        appointmentRepo.save(pa);
        notify.send(memberId, member.getName(), "部门调整通知",
                "你已被调整至「" + dept.getName() + "」，请及时联系新部门负责人。", "MEMBER", "TRANSFER", memberId);
        return member;
    }

    @Transactional
    public Member leave(Long memberId, Map<String, Object> body) {
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        if ("LEFT".equals(member.getStatus()) || "REMOVED".equals(member.getStatus())) {
            throw new BusinessException("该会员已离会");
        }
        boolean force = Params.bool(body, "force");
        LocalDate plan = Params.date(body, "leaveDate");
        if (!force) {
            LocalDate earliest = addWorkdays(LocalDate.now(), 15);
            if (plan == null || plan.isBefore(earliest)) {
                throw new BusinessException("自愿退会须提前 15 个工作日提出，最早可于 " + earliest + " 离会");
            }
        }
        member.setStatus("LEFT");
        member.setLeaveDate(plan == null ? LocalDate.now() : plan);
        member.setNote(appendNote(member.getNote(), "退会原因：" + Params.str(body, "reason", "个人原因")));
        memberRepo.save(member);
        return member;
    }

    @Transactional
    public Member remove(Long memberId, Map<String, Object> body) {
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        boolean force = Params.bool(body, "force");
        if (!force) {
            LocalDate earliest = addWorkdays(LocalDate.now(), 3);
            if (LocalDate.now().isBefore(earliest)) {
                // 除名需提前 3 个工作日告知，此处以记录告知日期的方式约束
                throw new BusinessException("除名须提前 3 个工作日告知本人，请先完成告知程序或使用强制除名");
            }
        }
        member.setStatus("REMOVED");
        member.setLeaveDate(LocalDate.now());
        member.setNote(appendNote(member.getNote(), "除名原因：" + Params.str(body, "reason", "严重违纪")));
        memberRepo.save(member);
        return member;
    }

    @Transactional
    public Member changeType(Long memberId, String type) {
        if (!Set.of("OBSERVER", "MEMBER", "LAB_MEMBER").contains(type)) {
            throw new BusinessException("不支持的会员类型：" + type);
        }
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        member.setMemberType(type);
        if ("OBSERVER".equals(type)) member.setStatus("OBSERVE_LIST");
        else if ("ACTIVE".equals(member.getStatus())) member.setStatus("ACTIVE");
        memberRepo.save(member);
        notify.send(memberId, member.getName(), "会员类型变更",
                "你的会员类型已调整为「" + memberTypeLabel(type) + "」。", "MEMBER", "PROMOTE", memberId);
        return member;
    }

    @Transactional
    public List<SemesterRegistration> generateRegistrations(String semester) {
        if (semester == null || semester.isBlank()) throw new BusinessException("学期不能为空");
        List<Member> members = memberRepo.findAll().stream()
                .filter(m -> "ACTIVE".equals(m.getStatus()) || "OBSERVE_LIST".equals(m.getStatus())).toList();
        long totalTasks = taskRepo.count();
        List<SemesterRegistration> out = new ArrayList<>();
        for (Member m : members) {
            SemesterRegistration reg = regRepo.findByMemberIdAndSemester(m.getId(), semester).orElseGet(SemesterRegistration::new);
            reg.setMemberId(m.getId());
            reg.setMemberName(m.getName());
            reg.setSemester(semester);
            reg.setTotalTasks((int) totalTasks);
            long done = checkinRepo.findByMemberId(m.getId()).stream()
                    .filter(c -> "DONE".equals(c.getStatus())).count();
            reg.setCompletedTasks((int) done);
            reg.setTrainingCompletionRate(rate(done, totalTasks));
            long attTotal = attendanceRepo.countByMemberId(m.getId());
            long present = attendanceRepo.countByMemberIdAndStatus(m.getId(), "PRESENT");
            reg.setAttendanceRate(rate(present, attTotal));
            reg.setAssessmentStatus("PENDING");
            regRepo.save(reg);
            out.add(reg);
        }
        return out;
    }

    @Transactional
    public SemesterRegistration assess(Long regId) {
        SemesterRegistration reg = regRepo.findById(regId)
                .orElseThrow(() -> new BusinessException("学期注册记录不存在"));
        Member member = memberRepo.findById(reg.getMemberId())
                .orElseThrow(() -> new BusinessException("会员不存在"));
        long totalTasks = taskRepo.count();
        long done = checkinRepo.findByMemberId(member.getId()).stream()
                .filter(c -> "DONE".equals(c.getStatus())).count();
        long attTotal = attendanceRepo.countByMemberId(member.getId());
        long present = attendanceRepo.countByMemberIdAndStatus(member.getId(), "PRESENT");
        reg.setTotalTasks((int) totalTasks);
        reg.setCompletedTasks((int) done);
        reg.setTrainingCompletionRate(rate(done, totalTasks));
        reg.setAttendanceRate(rate(present, attTotal));
        boolean pass = reg.getTrainingCompletionRate().compareTo(new BigDecimal("60")) >= 0
                && reg.getAttendanceRate().compareTo(new BigDecimal("50")) >= 0;
        reg.setAssessmentStatus(pass ? "PASS" : "FAIL");
        reg.setAssessedAt(LocalDateTime.now());
        member.setAssessmentStatus(pass ? "PASS" : "FAIL");
        if (!pass) {
            member.setStatus("OBSERVE_LIST");
            member.setMemberType("OBSERVER");
        }
        memberRepo.save(member);
        regRepo.save(reg);
        notify.send(member.getId(), member.getName(), "学期考核结果通知",
                pass ? "你本学期考核合格，继续保持！" : "你本学期考核不合格，已转入观察名单，请按培养计划补足训练与出勤。",
                "MEMBER", "SEMESTER", reg.getId());
        return reg;
    }

    @Transactional
    public Map<String, Object> assessAll(String semester) {
        List<SemesterRegistration> regs = regRepo.findBySemester(semester);
        if (regs.isEmpty()) generateRegistrations(semester);
        regs = regRepo.findBySemester(semester);
        int pass = 0, fail = 0;
        for (SemesterRegistration reg : regs) {
            SemesterRegistration r = assess(reg.getId());
            if ("PASS".equals(r.getAssessmentStatus())) pass++; else fail++;
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("semester", semester);
        out.put("pass", pass);
        out.put("fail", fail);
        out.put("total", regs.size());
        return out;
    }

    public List<Map<String, Object>> attendanceWarnings() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Member m : memberRepo.findAll()) {
            if (!"ACTIVE".equals(m.getStatus()) && !"OBSERVE_LIST".equals(m.getStatus())) continue;
            long total = attendanceRepo.countByMemberId(m.getId());
            long absent = attendanceRepo.countByMemberIdAndStatus(m.getId(), "ABSENT");
            long present = attendanceRepo.countByMemberIdAndStatus(m.getId(), "PRESENT");
            BigDecimal rate = rate(present, total);
            if (absent >= 3 || (total > 0 && rate.compareTo(new BigDecimal("50")) < 0)) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("memberId", m.getId());
                row.put("name", m.getName());
                row.put("studentNo", m.getStudentNo());
                row.put("memberType", m.getMemberType());
                row.put("total", total);
                row.put("present", present);
                row.put("absent", absent);
                row.put("attendanceRate", rate);
                row.put("reason", absent >= 3 ? "无正当理由缺勤 " + absent + " 次" : "出勤率低于 50%");
                out.add(row);
            }
        }
        out.sort(Comparator.comparing(o -> String.valueOf(o.get("attendanceRate"))));
        return out;
    }

    public List<Map<String, Object>> orgTree() {
        List<Map<String, Object>> out = new ArrayList<>();
        List<Department> depts = deptRepo.findAllByOrderBySortOrderAsc();
        for (Department d : depts) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", d.getId());
            row.put("name", d.getName());
            row.put("code", d.getCode());
            row.put("type", d.getType());
            row.put("leaderName", d.getLeaderName());
            row.put("description", d.getDescription());
            row.put("memberCount", memberRepo.findByDepartmentId(d.getId()).size());
            out.add(row);
        }
        long unassigned = memberRepo.findAll().stream()
                .filter(m -> m.getDepartmentId() == null && "ACTIVE".equals(m.getStatus())).count();
        Map<String, Object> other = new LinkedHashMap<>();
        other.put("id", null);
        other.put("name", "未分配部门");
        other.put("code", "NONE");
        other.put("memberCount", unassigned);
        out.add(other);
        return out;
    }

    private BigDecimal rate(long part, long total) {
        if (total <= 0) return BigDecimal.ZERO;
        return BigDecimal.valueOf(part * 100.0 / total).setScale(1, RoundingMode.HALF_UP);
    }

    private LocalDate addWorkdays(LocalDate start, int days) {
        LocalDate d = start;
        int added = 0;
        while (added < days) {
            d = d.plusDays(1);
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) added++;
        }
        return d;
    }

    private String appendNote(String old, String add) {
        if (old == null || old.isBlank()) return add;
        return old + "；" + add;
    }
}
