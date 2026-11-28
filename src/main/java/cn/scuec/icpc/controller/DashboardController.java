package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
import cn.scuec.icpc.security.SessionUser;
import cn.scuec.icpc.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final MemberRepository memberRepo;
    private final DepartmentRepository departmentRepo;
    private final MembershipApplicationRepository applicationRepo;
    private final FinanceRecordRepository financeRepo;
    private final ActivityRepository activityRepo;
    private final ContestRepository contestRepo;
    private final TeamRepository teamRepo;
    private final TrainingTaskRepository taskRepo;
    private final TrainingCheckinRepository checkinRepo;
    private final AttendanceRepository attendanceRepo;
    private final AnnouncementRepository announcementRepo;
    private final UserAccountRepository userRepo;
    private final ProblemRepository problemRepo;

    @GetMapping
    public ApiResponse<Map<String, Object>> dashboard() {
        SessionUser user = UserContext.require();
        Map<String, Object> out = new LinkedHashMap<>();
        List<Member> members = memberRepo.findAll();
        Map<String, Long> byType = new LinkedHashMap<>();
        for (Member m : members) {
            byType.merge(m.getMemberType() == null ? "UNKNOWN" : m.getMemberType(), 1L, Long::sum);
        }
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (Member m : members) {
            byStatus.merge(m.getStatus() == null ? "UNKNOWN" : m.getStatus(), 1L, Long::sum);
        }
        out.put("memberTotal", members.size());
        out.put("memberByType", byType);
        out.put("memberByStatus", byStatus);
        out.put("accountTotal", userRepo.count());
        out.put("departmentTotal", departmentRepo.count());
        out.put("teamTotal", teamRepo.count());
        out.put("contestTotal", contestRepo.count());
        out.put("activityTotal", activityRepo.count());
        out.put("problemTotal", problemRepo.count());

        List<Map<String, Object>> deptStats = new ArrayList<>();
        for (Department d : departmentRepo.findAll()) {
            long count = members.stream().filter(m -> d.getId().equals(m.getDepartmentId())).count();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("name", d.getName());
            row.put("count", count);
            deptStats.add(row);
        }
        out.put("departmentStats", deptStats);

        BigDecimal income = BigDecimal.ZERO;
        BigDecimal expense = BigDecimal.ZERO;
        Map<String, BigDecimal> categories = new LinkedHashMap<>();
        for (FinanceRecord f : financeRepo.findAll()) {
            BigDecimal amount = f.getAmount() == null ? BigDecimal.ZERO : f.getAmount();
            if ("APPROVED".equals(f.getApprovalStatus())) {
                if ("INCOME".equals(f.getType())) income = income.add(amount);
                else expense = expense.add(amount);
                categories.merge(f.getCategory() == null ? "其他" : f.getCategory(), amount, BigDecimal::add);
            }
        }
        Map<String, Object> finance = new LinkedHashMap<>();
        finance.put("income", income);
        finance.put("expense", expense);
        finance.put("balance", income.subtract(expense));
        finance.put("categories", categories);
        out.put("finance", finance);

        long pendingApplications = applicationRepo.findAll().stream()
                .filter(a -> "SUBMITTED".equals(a.getStatus()) || "INTERVIEW".equals(a.getStatus())).count();
        long pendingFinance = financeRepo.findAll().stream().filter(f -> "PENDING".equals(f.getApprovalStatus())).count();
        long pendingActivities = activityRepo.findAll().stream().filter(a -> "PENDING".equals(a.getStatus())).count();
        out.put("pending", Map.of("applications", pendingApplications, "finance", pendingFinance,
                "activities", pendingActivities));

        LocalDate today = LocalDate.now();
        List<Activity> upcoming = activityRepo.findAll().stream()
                .filter(a -> a.getStartTime() != null && !a.getStartTime().isBefore(today.atStartOfDay()))
                .sorted(Comparator.comparing(Activity::getStartTime)).limit(5).toList();
        out.put("upcomingActivities", upcoming);

        LocalDateTime weekStart = today.minusDays(6).atStartOfDay();
        List<Object[]> trend = new ArrayList<>();
        Map<String, Long> checkinTrend = new LinkedHashMap<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate d = today.minusDays(i);
            long c = checkinRepo.findAll().stream()
                    .filter(x -> x.getCompletedAt() != null && d.equals(x.getCompletedAt().toLocalDate())
                            && "DONE".equals(x.getStatus())).count();
            checkinTrend.put(d.toString(), c);
        }
        out.put("checkinTrend", checkinTrend);
        out.put("myMemberId", user.getMemberId());
        out.put("myRole", user.getRole().getLabel());
        List<Announcement> notices = announcementRepo.findByStatusOrderByPinnedDescPublishAtDesc("PUBLISHED");
        out.put("latestAnnouncements", notices.stream().limit(5).toList());
        if (user.getMemberId() != null) {
            long myTasks = taskRepo.findAll().stream().filter(t -> "OPEN".equals(t.getStatus())).count();
            out.put("myOpenTasks", myTasks);
            out.put("myTeam", teamRepo.findAll().stream()
                    .filter(t -> t.getCaptainId().equals(user.getMemberId())).findFirst().orElse(null));
        }
        return ApiResponse.ok(out);
    }
}
