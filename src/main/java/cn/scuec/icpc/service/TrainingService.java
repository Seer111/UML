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
import java.time.temporal.WeekFields;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingPlanRepository planRepo;
    private final TrainingTaskRepository taskRepo;
    private final TrainingCheckinRepository checkinRepo;
    private final MemberRepository memberRepo;
    private final AttendanceRepository attendanceRepo;
    private final SimulationMatchRepository matchRepo;

    @Transactional
    public TrainingPlan createPlan(Map<String, Object> body) {
        TrainingPlan p = new TrainingPlan();
        p.setTitle(Params.str(body, "title"));
        if (p.getTitle() == null || p.getTitle().isBlank()) throw new BusinessException("计划名称不能为空");
        p.setTerm(Params.str(body, "term", FinanceService.currentSemester()));
        p.setPhase(Params.str(body, "phase", "BASIC"));
        p.setStartDate(Params.date(body, "startDate"));
        p.setEndDate(Params.date(body, "endDate"));
        p.setWeeklyFrequency(Params.intOr(body, "weeklyFrequency", 3));
        p.setDailyHours(Params.intOr(body, "dailyHours", 2));
        p.setModules(Params.str(body, "modules"));
        p.setGoal(Params.str(body, "goal"));
        p.setDepartmentId(Params.lng(body, "departmentId"));
        p.setStatus("DRAFT");
        return planRepo.save(p);
    }

    @Transactional
    public TrainingPlan publishPlan(Long id) {
        TrainingPlan p = planRepo.findById(id).orElseThrow(() -> new BusinessException("训练计划不存在"));
        p.setStatus("PUBLISHED");
        return planRepo.save(p);
    }

    @Transactional
    public TrainingTask createTask(Map<String, Object> body) {
        Long planId = Params.reqLng(body, "planId", "所属计划");
        planRepo.findById(planId).orElseThrow(() -> new BusinessException("训练计划不存在"));
        TrainingTask t = new TrainingTask();
        t.setPlanId(planId);
        t.setTitle(Params.str(body, "title"));
        if (t.getTitle() == null || t.getTitle().isBlank()) throw new BusinessException("任务标题不能为空");
        t.setType(Params.str(body, "type", "WEEKLY"));
        t.setProblemSetId(Params.lng(body, "problemSetId"));
        t.setAssigneeScope(Params.str(body, "assigneeScope", "ALL"));
        t.setScopeId(Params.lng(body, "scopeId"));
        t.setDeadline(Params.dt(body, "deadline"));
        t.setRequirement(Params.str(body, "requirement"));
        t.setStatus("OPEN");
        t.setPublishAt(LocalDateTime.now());
        return taskRepo.save(t);
    }

    @Transactional
    public TrainingCheckin checkin(Long taskId, Map<String, Object> body) {
        TrainingTask task = taskRepo.findById(taskId).orElseThrow(() -> new BusinessException("训练任务不存在"));
        Long memberId = requireMemberId();
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员档案不存在"));
        String status = Params.str(body, "status", "DONE");
        if (!Set.of("DONE", "LEAVE", "MISSED").contains(status)) throw new BusinessException("打卡状态不合法");
        String leaveReason = Params.str(body, "leaveReason");
        if ("LEAVE".equals(status) && (leaveReason == null || leaveReason.isBlank())) {
            throw new BusinessException("请假必须填写原因");
        }
        TrainingCheckin c = checkinRepo.findByTaskIdAndMemberId(taskId, memberId).orElseGet(TrainingCheckin::new);
        c.setTaskId(taskId);
        c.setMemberId(memberId);
        c.setMemberName(member.getName());
        c.setStatus(status);
        c.setCompletedAt("DONE".equals(status) ? LocalDateTime.now() : null);
        c.setDurationMinutes(Params.intOr(body, "durationMinutes", 0));
        c.setProblemsSolved(Params.intOr(body, "problemsSolved", 0));
        c.setNote(Params.str(body, "note"));
        c.setLeaveReason(leaveReason);
        if ("DONE".equals(status) && c.getDurationMinutes() != null && c.getDurationMinutes() < 0) {
            throw new BusinessException("训练时长不能为负数");
        }
        return checkinRepo.save(c);
    }

    public List<Map<String, Object>> myTasks() {
        Long memberId = UserContext.get() == null ? null : UserContext.get().getMemberId();
        if (memberId == null) return List.of();
        List<TrainingTask> tasks = taskRepo.findAll();
        tasks.sort(Comparator.comparing(TrainingTask::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())));
        List<Map<String, Object>> out = new ArrayList<>();
        for (TrainingTask t : tasks) {
            TrainingCheckin c = checkinRepo.findByTaskIdAndMemberId(t.getId(), memberId).orElse(null);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("task", t);
            row.put("checkin", c);
            out.add(row);
        }
        return out;
    }

    public Map<String, Object> myStats() {
        Long memberId = requireMemberId();
        List<TrainingCheckin> checkins = checkinRepo.findByMemberId(memberId);
        long done = checkins.stream().filter(c -> "DONE".equals(c.getStatus())).count();
        long totalMinutes = checkins.stream().filter(c -> "DONE".equals(c.getStatus()))
                .mapToLong(c -> c.getDurationMinutes() == null ? 0 : c.getDurationMinutes()).sum();
        Map<String, Long> weeklyMinutes = new LinkedHashMap<>();
        WeekFields wf = WeekFields.ISO;
        for (TrainingCheckin c : checkins) {
            if (!"DONE".equals(c.getStatus()) || c.getCompletedAt() == null) continue;
            LocalDate d = c.getCompletedAt().toLocalDate();
            String key = d.getYear() + "-W" + d.get(wf.weekOfWeekBasedYear());
            weeklyMinutes.merge(key, (long) (c.getDurationMinutes() == null ? 0 : c.getDurationMinutes()), Long::sum);
        }
        long attTotal = attendanceRepo.countByMemberId(memberId);
        long present = attendanceRepo.countByMemberIdAndStatus(memberId, "PRESENT");
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("memberId", memberId);
        out.put("completedTasks", done);
        out.put("totalMinutes", totalMinutes);
        out.put("totalHours", BigDecimal.valueOf(totalMinutes / 60.0).setScale(1, RoundingMode.HALF_UP));
        out.put("weeklyMinutes", weeklyMinutes);
        out.put("attendanceTotal", attTotal);
        out.put("attendancePresent", present);
        out.put("attendanceRate", attTotal == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(present * 100.0 / attTotal).setScale(1, RoundingMode.HALF_UP));
        return out;
    }

    public Map<String, Object> observerEligibility(Long memberId) {
        Member member = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        List<TrainingCheckin> checkins = checkinRepo.findByMemberId(memberId);
        long qualified = checkins.stream().filter(c -> "DONE".equals(c.getStatus()))
                .filter(c -> c.getDurationMinutes() != null && c.getDurationMinutes() >= 90).count();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("memberId", memberId);
        out.put("name", member.getName());
        out.put("memberType", member.getMemberType());
        out.put("qualifiedSessions", qualified);
        out.put("requiredSessions", 8);
        out.put("eligible", qualified >= 8);
        out.put("message", qualified >= 8 ? "已满足第一学期观察会员训练次数要求" : "尚差 " + (8 - qualified) + " 次不少于 90 分钟的训练");
        return out;
    }

    @Transactional
    public Attendance recordAttendance(Map<String, Object> body) {
        Long memberId = Params.reqLng(body, "memberId", "会员");
        Member m = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        Attendance a = new Attendance();
        a.setMemberId(memberId);
        a.setMemberName(m.getName());
        a.setEventType(Params.str(body, "eventType", "TRAINING"));
        a.setEventId(Params.lng(body, "eventId"));
        a.setEventName(Params.str(body, "eventName", "日常训练"));
        a.setAttendDate(Params.date(body, "attendDate") == null ? LocalDate.now() : Params.date(body, "attendDate"));
        a.setStatus(Params.str(body, "status", "PRESENT"));
        a.setNote(Params.str(body, "note"));
        return attendanceRepo.save(a);
    }

    @Transactional
    public Map<String, Object> recordSimulation(Map<String, Object> body) {
        SimulationMatch m = new SimulationMatch();
        m.setContestName(Params.str(body, "contestName", "队内模拟赛"));
        m.setMatchDate(Params.date(body, "matchDate") == null ? LocalDate.now() : Params.date(body, "matchDate"));
        m.setTeamId(Params.lng(body, "teamId"));
        m.setTeamName(Params.str(body, "teamName"));
        m.setRankNo(Params.integer(body, "rankNo"));
        m.setSolvedCount(Params.intOr(body, "solvedCount", 0));
        m.setPenalties(Params.intOr(body, "penalties", 0));
        m.setAnalysis(Params.str(body, "analysis"));
        m.setRuleNotes(Params.str(body, "ruleNotes"));
        matchRepo.save(m);
        LocalDate monday = m.getMatchDate().with(DayOfWeek.MONDAY);
        long weekCount = matchRepo.findByMatchDateBetween(monday, monday.plusDays(6)).stream()
                .filter(x -> m.getTeamId() == null || m.getTeamId().equals(x.getTeamId())).count();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("match", m);
        out.put("weeklyCount", weekCount);
        out.put("warning", weekCount < 3 ? "本周模拟赛不足 3 次，请补足组队训练频次" : null);
        return out;
    }

    private Long requireMemberId() {
        Long memberId = UserContext.get() == null ? null : UserContext.get().getMemberId();
        if (memberId == null) throw new BusinessException("当前账号未绑定会员档案");
        return memberId;
    }
}
