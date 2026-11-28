package cn.scuec.icpc.security;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.UserAccount;
import cn.scuec.icpc.repository.UserAccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER = "ICPCLAB_USER";

    private final UserAccountRepository userRepository;
    private final Permissions permissions;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                             @NonNull Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod method)) return true;
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) return true;

        String uri = request.getRequestURI();
        if (uri.equals("/api/auth/login")) return true;

        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null : (SessionUser) session.getAttribute(SESSION_USER);
        if (user == null) {
            return reject(response, 401, "未登录或登录已过期");
        }

        // 每次请求校验账号状态，禁用后立即失效
        UserAccount account = userRepository.findById(user.getUserId()).orElse(null);
        if (account == null || !"ACTIVE".equals(account.getStatus())) {
            session.invalidate();
            return reject(response, 401, "账号已被禁用，请联系系统管理员");
        }
        user.setRole(account.getRole());
        user.setRealName(account.getRealName());
        user.setMemberId(account.getMemberId());
        UserContext.set(user);

        RequirePerm perm = AnnotatedElementUtils.findMergedAnnotation(method.getMethod(), RequirePerm.class);
        if (perm == null) {
            perm = AnnotatedElementUtils.findMergedAnnotation(method.getBeanType(), RequirePerm.class);
        }
        if (perm != null) {
            Module module;
            try {
                module = Module.valueOf(perm.module());
            } catch (IllegalArgumentException ex) {
                module = Module.SELF;
            }
            PermissionLevel required = perm.level();
            if (!permissions.allow(user.getRole(), module, required)) {
                return reject(response, 403, "当前角色无权执行该操作（" + module.getLabel() + "）");
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
                                @NonNull Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean reject(HttpServletResponse response, int code, String message) throws Exception {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(ApiResponse.error(code, message)));
        return false;
    }
}
