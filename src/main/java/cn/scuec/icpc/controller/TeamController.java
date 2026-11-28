package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.AbilityAssessment;
import cn.scuec.icpc.entity.Team;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService service;

    @PostMapping
    @RequirePerm(module = "TEAM", level = PermissionLevel.WRITE)
    public ApiResponse<Team> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.create(body));
    }

    @PostMapping("/{id}/adjust")
    @RequirePerm(module = "TEAM", level = PermissionLevel.WRITE)
    public ApiResponse<Team> adjust(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.adjust(id, body));
    }

    @PostMapping("/{id}/publish")
    @RequirePerm(module = "TEAM", level = PermissionLevel.WRITE)
    public ApiResponse<Team> publish(@PathVariable Long id) {
        return ApiResponse.ok(service.publish(id));
    }

    @GetMapping("/{id}")
    @RequirePerm(module = "TEAM", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> detail(@PathVariable Long id) {
        return ApiResponse.ok(service.detail(id));
    }

    @PostMapping("/assessments")
    @RequirePerm(module = "TEAM", level = PermissionLevel.WRITE)
    public ApiResponse<AbilityAssessment> assess(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.assess(body));
    }

    @PostMapping("/suggestions")
    @RequirePerm(module = "TEAM", level = PermissionLevel.READ)
    public ApiResponse<List<Map<String, Object>>> suggestions(@RequestBody(required = false) Map<String, Object> body) {
        return ApiResponse.ok(service.suggestions(body == null ? Map.of() : body));
    }
}
