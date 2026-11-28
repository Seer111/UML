package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.Member;
import cn.scuec.icpc.entity.SemesterRegistration;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.MemberFlowService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/member-flow")
@RequiredArgsConstructor
public class MemberFlowController {

    private final MemberFlowService service;

    @PostMapping("/applications/{id}/review")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> review(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.reviewApplication(id, body));
    }

    @PostMapping("/members/{id}/transfer")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<Member> transfer(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.transfer(id, body));
    }

    @PostMapping("/members/{id}/leave")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<Member> leave(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.leave(id, body));
    }

    @PostMapping("/members/{id}/remove")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<Member> remove(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.remove(id, body));
    }

    @PostMapping("/members/{id}/type/{type}")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<Member> changeType(@PathVariable Long id, @PathVariable String type) {
        return ApiResponse.ok(service.changeType(id, type));
    }

    @PostMapping("/semesters/{semester}/generate")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<List<SemesterRegistration>> generate(@PathVariable String semester) {
        return ApiResponse.ok(service.generateRegistrations(semester));
    }

    @PostMapping("/semesters/{semester}/assess-all")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> assessAll(@PathVariable String semester) {
        return ApiResponse.ok(service.assessAll(semester));
    }

    @PostMapping("/semesters/registrations/{id}/assess")
    @RequirePerm(module = "MEMBER", level = PermissionLevel.WRITE)
    public ApiResponse<SemesterRegistration> assess(@PathVariable Long id) {
        return ApiResponse.ok(service.assess(id));
    }

    @GetMapping("/attendance-warnings")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.READ)
    public ApiResponse<List<Map<String, Object>>> warnings() {
        return ApiResponse.ok(service.attendanceWarnings());
    }

    @GetMapping("/org-tree")
    @RequirePerm(module = "ORG", level = PermissionLevel.READ)
    public ApiResponse<List<Map<String, Object>>> orgTree() {
        return ApiResponse.ok(service.orgTree());
    }
}
