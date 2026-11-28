package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.dto.AuthDtos;
import cn.scuec.icpc.entity.UserAccount;
import cn.scuec.icpc.repository.UserAccountRepository;
import cn.scuec.icpc.security.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Permissions permissions;

    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody AuthDtos.LoginRequest req,
                                                  HttpServletRequest request) {
        UserAccount account = userRepository.findByUsername(req.username().trim())
                .orElseThrow(() -> new BusinessException("账号或密码错误"));
        if (!"ACTIVE".equals(account.getStatus())) {
            throw new BusinessException("账号已被禁用，请联系系统管理员");
        }
        if (!passwordEncoder.matches(req.password(), account.getPasswordHash())) {
            throw new BusinessException("账号或密码错误");
        }
        account.setLastLoginAt(LocalDateTime.now());
        userRepository.save(account);

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        SessionUser user = new SessionUser(account.getId(), account.getUsername(), account.getRealName(),
                account.getRole(), account.getMemberId());
        request.getSession(true).setAttribute(AuthInterceptor.SESSION_USER, user);
        return ApiResponse.ok(payload(user));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    public ApiResponse<Map<String, Object>> me(HttpServletRequest request) {
        SessionUser user = UserContext.require();
        return ApiResponse.ok(payload(user));
    }

    @PostMapping("/change-password")
    public ApiResponse<Void> changePassword(@Valid @RequestBody AuthDtos.ChangePasswordRequest req) {
        SessionUser user = UserContext.require();
        UserAccount account = userRepository.findById(user.getUserId())
                .orElseThrow(() -> new BusinessException("账号不存在"));
        if (!passwordEncoder.matches(req.oldPassword(), account.getPasswordHash())) {
            throw new BusinessException("原密码不正确");
        }
        if (req.newPassword().length() < 6) {
            throw new BusinessException("新密码长度不能少于 6 位");
        }
        account.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        userRepository.save(account);
        return ApiResponse.ok();
    }

    private Map<String, Object> payload(SessionUser user) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getUserId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole().name());
        data.put("roleLabel", user.getRole().getLabel());
        data.put("memberId", user.getMemberId());
        Map<String, String> perms = new LinkedHashMap<>();
        for (cn.scuec.icpc.security.Module module : cn.scuec.icpc.security.Module.values()) {
            PermissionLevel level = permissions.level(user.getRole(), module);
            if (level != PermissionLevel.NONE) perms.put(module.name(), level.name());
        }
        data.put("permissions", perms);
        return data;
    }
}
