package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.Contest;
import cn.scuec.icpc.entity.ContestRegistration;
import cn.scuec.icpc.entity.ContestResult;
import cn.scuec.icpc.entity.XcpcRanking;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.ContestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contests")
@RequiredArgsConstructor
public class ContestController {

    private final ContestService service;

    @PostMapping
    @RequirePerm(module = "CONTEST", level = PermissionLevel.WRITE)
    public ApiResponse<Contest> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.create(body));
    }

    @PostMapping("/{id}/register")
    @RequirePerm(module = "CONTEST", level = PermissionLevel.READ)
    public ApiResponse<ContestRegistration> register(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        return ApiResponse.ok(service.register(id, body == null ? Map.of() : body));
    }

    @PostMapping("/registrations/{id}/review")
    @RequirePerm(module = "CONTEST", level = PermissionLevel.WRITE)
    public ApiResponse<ContestRegistration> review(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.review(id, body));
    }

    @PostMapping("/results")
    @RequirePerm(module = "CONTEST", level = PermissionLevel.WRITE)
    public ApiResponse<ContestResult> result(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.recordResult(body));
    }

    @PostMapping("/xcpc-ranking/{season}/compute")
    @RequirePerm(module = "CONTEST", level = PermissionLevel.WRITE)
    public ApiResponse<List<XcpcRanking>> compute(@PathVariable String season) {
        return ApiResponse.ok(service.computeXcpcRanking(season));
    }

    @PostMapping("/xcpc-ranking/{season}/assign")
    @RequirePerm(module = "CONTEST", level = PermissionLevel.WRITE)
    public ApiResponse<List<XcpcRanking>> assign(@PathVariable String season, @RequestParam int quota) {
        return ApiResponse.ok(service.assignStation(season, quota));
    }
}
