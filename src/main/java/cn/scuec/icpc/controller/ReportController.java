package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
import cn.scuec.icpc.security.PermissionLevel;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final MemberRepository memberRepo;
    private final DepartmentRepository departmentRepo;
    private final FinanceRecordRepository financeRepo;
    private final TrainingCheckinRepository checkinRepo;
    private final TrainingTaskRepository taskRepo;
    private final ContestResultRepository resultRepo;
    private final TeamRepository teamRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final AttendanceRepository attendanceRepo;

    @GetMapping("/export")
    @RequirePerm(module = "REPORT", level = PermissionLevel.READ)
    public void export(@RequestParam String type,
                       @RequestParam(required = false) String semester,
                       HttpServletResponse response) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook()) {
            Sheet sheet = wb.createSheet(titleOf(type));
            String[] headers;
            List<String[]> rows = new ArrayList<>();
            switch (type) {
                case "members" -> {
                    headers = new String[]{"学号", "姓名", "性别", "年级", "专业", "班级", "会员类型", "所属部门", "状态", "考核状态", "入会日期", "电话"};
                    Map<Long, String> depts = new HashMap<>();
                    departmentRepo.findAll().forEach(d -> depts.put(d.getId(), d.getName()));
                    for (Member m : memberRepo.findAll()) {
                        rows.add(new String[]{s(m.getStudentNo()), s(m.getName()), s(m.getGender()), s(m.getGrade()),
                                s(m.getMajor()), s(m.getClassName()), s(m.getMemberType()),
                                s(depts.get(m.getDepartmentId())), s(m.getStatus()), s(m.getAssessmentStatus()),
                                s(m.getJoinDate()), s(m.getPhone())});
                    }
                }
                case "finance" -> {
                    headers = new String[]{"日期", "类型", "类别", "金额", "审批状态", "会长", "指导老师", "财务", "经办人", "学期", "说明"};
                    for (FinanceRecord f : financeRepo.findAll()) {
                        if (semester != null && !semester.isBlank() && !semester.equals(f.getSemester())) continue;
                        rows.add(new String[]{s(f.getOccurDate()), "INCOME".equals(f.getType()) ? "收入" : "支出",
                                s(f.getCategory()), f.getAmount() == null ? "" : f.getAmount().toPlainString(),
                                s(f.getApprovalStatus()), yes(f.getPresidentApproved()), yes(f.getAdvisorApproved()),
                                yes(f.getFinanceApproved()), s(f.getApprover()), s(f.getSemester()), s(f.getDescription())});
                    }
                }
                case "training" -> {
                    headers = new String[]{"会员", "任务", "状态", "完成时间", "时长(分钟)", "题数", "备注"};
                    Map<Long, String> tasks = new HashMap<>();
                    taskRepo.findAll().forEach(t -> tasks.put(t.getId(), t.getTitle()));
                    for (TrainingCheckin c : checkinRepo.findAll()) {
                        rows.add(new String[]{s(c.getMemberName()), s(tasks.get(c.getTaskId())), s(c.getStatus()),
                                s(c.getCompletedAt()), s(c.getDurationMinutes()), s(c.getProblemsSolved()), s(c.getNote())});
                    }
                }
                case "contests" -> {
                    headers = new String[]{"赛事", "队伍", "成员", "名次", "奖项", "解题数", "得分", "备注"};
                    for (ContestResult r : resultRepo.findAll()) {
                        rows.add(new String[]{s(r.getContestName()), s(r.getTeamName()), s(r.getMemberName()),
                                s(r.getRankNo()), s(r.getAward()), s(r.getSolvedCount()),
                                r.getScore() == null ? "" : r.getScore().toPlainString(), s(r.getNote())});
                    }
                }
                case "teams" -> {
                    headers = new String[]{"队伍", "队长", "人数", "状态", "公示", "组建日期", "平均能力", "成员"};
                    for (Team t : teamRepo.findAll()) {
                        String members = String.join("、", teamMemberRepo.findByTeamId(t.getId()).stream()
                                .filter(x -> x.getLeaveDate() == null).map(TeamMember::getMemberName).toList());
                        rows.add(new String[]{s(t.getName()), s(t.getCaptainName()), s(t.getMemberCount()),
                                s(t.getStatus()), Boolean.TRUE.equals(t.getPublished()) ? "是" : "否",
                                s(t.getFormedDate()), t.getAvgScore() == null ? "" : t.getAvgScore().toPlainString(), members});
                    }
                }
                case "attendance" -> {
                    headers = new String[]{"会员", "活动类型", "活动", "日期", "状态", "备注"};
                    for (Attendance a : attendanceRepo.findAll()) {
                        rows.add(new String[]{s(a.getMemberName()), s(a.getEventType()), s(a.getEventName()),
                                s(a.getAttendDate()), s(a.getStatus()), s(a.getNote())});
                    }
                }
                default -> throw new IllegalArgumentException("不支持的报表类型：" + type);
            }
            CellStyle headStyle = wb.createCellStyle();
            Font bold = wb.createFont();
            bold.setBold(true);
            headStyle.setFont(bold);
            headStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = head.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headStyle);
                sheet.setColumnWidth(i, Math.min(40, Math.max(12, headers[i].length() * 4)) * 256);
            }
            for (int r = 0; r < rows.size(); r++) {
                Row row = sheet.createRow(r + 1);
                String[] data = rows.get(r);
                for (int c = 0; c < data.length; c++) row.createCell(c).setCellValue(data[c]);
            }
            String fileName = URLEncoder.encode(titleOf(type) + "_" + LocalDate.now() + ".xlsx",
                    StandardCharsets.UTF_8).replace("+", "%20");
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);
            try (OutputStream os = response.getOutputStream()) {
                wb.write(os);
                os.flush();
            }
        }
    }

    @GetMapping("/overview")
    @RequirePerm(module = "REPORT", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> overview() {
        Map<String, Object> out = new LinkedHashMap<>();
        long members = memberRepo.count();
        long active = memberRepo.findAll().stream().filter(m -> "ACTIVE".equals(m.getStatus())).count();
        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        for (FinanceRecord f : financeRepo.findAll()) {
            if (!"APPROVED".equals(f.getApprovalStatus()) || f.getAmount() == null) continue;
            if ("INCOME".equals(f.getType())) income = income.add(f.getAmount());
            else expense = expense.add(f.getAmount());
        }
        out.put("members", members);
        out.put("activeMembers", active);
        out.put("income", income);
        out.put("expense", expense);
        out.put("balance", income.subtract(expense));
        out.put("teams", teamRepo.count());
        out.put("contests", resultRepo.count());
        out.put("checkins", checkinRepo.count());
        return ApiResponse.ok(out);
    }

    private String titleOf(String type) {
        return switch (type) {
            case "members" -> "会员台账";
            case "finance" -> "财务报表";
            case "training" -> "训练统计";
            case "contests" -> "竞赛成绩";
            case "teams" -> "队伍档案";
            case "attendance" -> "考勤记录";
            default -> "报表";
        };
    }

    private String s(Object o) { return o == null ? "" : String.valueOf(o); }
    private String yes(Boolean b) { return Boolean.TRUE.equals(b) ? "已审批" : "待审批"; }
}
