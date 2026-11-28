package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.Activity;
import cn.scuec.icpc.entity.ActivitySignup;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService service;

    @PostMapping
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<Activity> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.create(body));
    }

    @PutMapping("/{id}")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<Activity> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.update(id, body));
    }

    @PostMapping("/{id}/submit")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<Activity> submit(@PathVariable Long id) {
        return ApiResponse.ok(service.submit(id));
    }

    @PostMapping("/{id}/approve")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<Activity> approve(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.approve(id, body));
    }

    @PostMapping("/{id}/signup")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.READ)
    public ApiResponse<ActivitySignup> signup(@PathVariable Long id) {
        return ApiResponse.ok(service.signup(id));
    }

    @PostMapping("/signups/{signupId}/signin")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<ActivitySignup> signin(@PathVariable Long signupId) {
        return ApiResponse.ok(service.signin(signupId));
    }

    @PostMapping("/{id}/finish")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<Activity> finish(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.finish(id, body));
    }

    @PostMapping("/{id}/cancel")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.WRITE)
    public ApiResponse<Activity> cancel(@PathVariable Long id) {
        return ApiResponse.ok(service.cancel(id));
    }

    @GetMapping("/{id}")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @GetMapping("/my-signups")
    @RequirePerm(module = "ACTIVITY", level = PermissionLevel.READ)
    public ApiResponse<List<ActivitySignup>> mySignups() {
        return ApiResponse.ok(service.mySignups());
    }
}
