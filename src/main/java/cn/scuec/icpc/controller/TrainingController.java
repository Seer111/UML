package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.Attendance;
import cn.scuec.icpc.entity.TrainingCheckin;
import cn.scuec.icpc.entity.TrainingPlan;
import cn.scuec.icpc.entity.TrainingTask;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.service.TrainingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/training")
@RequiredArgsConstructor
public class TrainingController {

    private final TrainingService service;

    @PostMapping("/plans")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.WRITE)
    public ApiResponse<TrainingPlan> createPlan(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.createPlan(body));
    }

    @PostMapping("/plans/{id}/publish")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.WRITE)
    public ApiResponse<TrainingPlan> publishPlan(@PathVariable Long id) {
        return ApiResponse.ok(service.publishPlan(id));
    }

    @PostMapping("/tasks")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.WRITE)
    public ApiResponse<TrainingTask> createTask(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.createTask(body));
    }

    @PostMapping("/tasks/{id}/checkin")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.READ)
    public ApiResponse<TrainingCheckin> checkin(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.checkin(id, body));
    }

    @GetMapping("/my-tasks")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.READ)
    public ApiResponse<List<Map<String, Object>>> myTasks() {
        return ApiResponse.ok(service.myTasks());
    }

    @GetMapping("/my-stats")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> myStats() {
        return ApiResponse.ok(service.myStats());
    }

    @GetMapping("/observer-eligibility/{memberId}")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> eligibility(@PathVariable Long memberId) {
        return ApiResponse.ok(service.observerEligibility(memberId));
    }

    @PostMapping("/attendance")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.WRITE)
    public ApiResponse<Attendance> attendance(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.recordAttendance(body));
    }

    @PostMapping("/simulations")
    @RequirePerm(module = "TRAINING", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> simulation(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.recordSimulation(body));
    }
}
