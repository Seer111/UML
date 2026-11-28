package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.Election;
import cn.scuec.icpc.entity.ElectionCandidate;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.ElectionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/elections")
@RequiredArgsConstructor
public class ElectionController {

    private final ElectionService service;

    @PostMapping
    @RequirePerm(module = "ELECTION", level = PermissionLevel.WRITE)
    public ApiResponse<Election> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.create(body));
    }

    @PostMapping("/{id}/candidates")
    @RequirePerm(module = "ELECTION", level = PermissionLevel.WRITE)
    public ApiResponse<ElectionCandidate> addCandidate(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.addCandidate(id, body));
    }

    @PostMapping("/{id}/start")
    @RequirePerm(module = "ELECTION", level = PermissionLevel.WRITE)
    public ApiResponse<Election> start(@PathVariable Long id) {
        return ApiResponse.ok(service.start(id));
    }

    @PostMapping("/{id}/vote")
    public ApiResponse<Map<String, Object>> vote(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.vote(id, body));
    }

    @PostMapping("/{id}/tally")
    @RequirePerm(module = "ELECTION", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> tally(@PathVariable Long id) {
        return ApiResponse.ok(service.tally(id));
    }

    @GetMapping("/{id}")
    @RequirePerm(module = "ELECTION", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }
}
