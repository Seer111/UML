package cn.scuec.icpc.security;

import cn.scuec.icpc.entity.OperationLog;
import cn.scuec.icpc.repository.OperationLogRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

@Component
@RequiredArgsConstructor
public class AuditInterceptor implements HandlerInterceptor {

    private final OperationLogRepository logRepository;

    private long start;

    private static final Map<String, String> MODULE_NAMES = Map.ofEntries(
            Map.entry("members", "会员管理"), Map.entry("applications", "入会申请"),
            Map.entry("departments", "组织架构"), Map.entry("appointments", "职务任免"),
            Map.entry("elections", "换届选举"), Map.entry("documents", "章程制度"),
            Map.entry("rewards", "奖惩管理"), Map.entry("finances", "财务收支"),
            Map.entry("assets", "资产台账"), Map.entry("activities", "活动管理"),
            Map.entry("knowledge-points", "知识点"), Map.entry("problems", "题库"),
            Map.entry("problem-sets", "题单"), Map.entry("solutions", "题解"),
            Map.entry("training-plans", "训练计划"), Map.entry("training-tasks", "训练任务"),
            Map.entry("checkins", "训练打卡"), Map.entry("attendances", "考勤"),
            Map.entry("camps", "集训管理"), Map.entry("contests", "赛事管理"),
            Map.entry("contest-registrations", "赛事报名"), Map.entry("contest-results", "竞赛成绩"),
            Map.entry("teams", "组队管理"), Map.entry("assessments", "能力评估"),
            Map.entry("announcements", "通知公告"), Map.entry("messages", "消息中心"),
            Map.entry("semester-registrations", "学期注册"), Map.entry("users", "账号管理"),
            Map.entry("dict-items", "数据字典"), Map.entry("crud", "数据维护")
    );

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) {
        start = System.currentTimeMillis();
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        String method = request.getMethod();
        if ("GET".equals(method) || "OPTIONS".equals(method) || "HEAD".equals(method)) return;
        String uri = request.getRequestURI();
        if (!uri.startsWith("/api/") || uri.equals("/api/auth/login")) return;
        SessionUser user = UserContext.get();
        try {
            OperationLog log = new OperationLog();
            log.setOperator(user == null ? "anonymous" : user.getUsername());
            log.setAction(method);
            log.setTarget(uri);
            log.setHttpStatus(response.getStatus());
            log.setElapsedMs(System.currentTimeMillis() - start);
            log.setIp(clientIp(request));
            log.setModule(resolveModule(uri));
            log.setDetail(buildDetail(request));
            logRepository.save(log);
        } catch (Exception ignored) {
            // 日志失败不影响主业务
        }
    }

    private String resolveModule(String uri) {
        String[] parts = uri.split("/");
        if (parts.length > 2) {
            return MODULE_NAMES.getOrDefault(parts[2], parts[2]);
        }
        return "系统";
    }

    private String buildDetail(HttpServletRequest request) {
        String q = request.getQueryString();
        String detail = q == null ? "" : "?" + q;
        return detail.length() > 900 ? detail.substring(0, 900) : detail;
    }

    private String clientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
