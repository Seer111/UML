package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.FinanceRecord;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.FinanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService service;

    @PostMapping
    @RequirePerm(module = "FINANCE", level = PermissionLevel.WRITE)
    public ApiResponse<FinanceRecord> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.create(body));
    }

    @PostMapping("/{id}/approve")
    @RequirePerm(module = "FINANCE", level = PermissionLevel.WRITE)
    public ApiResponse<FinanceRecord> approve(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.approve(id, body));
    }

    @PostMapping("/{id}/publicize")
    @RequirePerm(module = "FINANCE", level = PermissionLevel.WRITE)
    public ApiResponse<FinanceRecord> publicize(@PathVariable Long id) {
        return ApiResponse.ok(service.publicize(id));
    }

    @GetMapping("/pending")
    @RequirePerm(module = "FINANCE", level = PermissionLevel.READ)
    public ApiResponse<List<FinanceRecord>> pending() {
        return ApiResponse.ok(service.pendingApprovals());
    }

    @GetMapping("/semester/{semester}")
    @RequirePerm(module = "FINANCE", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> semester(@PathVariable String semester) {
        return ApiResponse.ok(service.semesterReport(semester));
    }
}
