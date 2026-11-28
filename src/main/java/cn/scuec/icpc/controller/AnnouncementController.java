package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.RequirePerm;
import cn.scuec.icpc.entity.Announcement;
import cn.scuec.icpc.entity.Notification;
import cn.scuec.icpc.repository.AnnouncementRepository;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.security.SessionUser;
import cn.scuec.icpc.security.UserContext;
import cn.scuec.icpc.service.NoticeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AnnouncementController {

    private final AnnouncementRepository repo;
    private final NoticeService service;

    @GetMapping("/api/announcements")
    public ApiResponse<List<Announcement>> list(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return ApiResponse.ok(repo.findByStatus(status));
        }
        return ApiResponse.ok(repo.findByStatusOrderByPinnedDescPublishAtDesc("PUBLISHED"));
    }

    @GetMapping("/api/announcements/{id}")
    public ApiResponse<Announcement> detail(@PathVariable Long id) {
        return ApiResponse.ok(repo.findById(id).orElseThrow(() -> new BusinessException("公告不存在")));
    }

    @PostMapping("/api/announcements")
    @RequirePerm(module = "NOTICE", level = PermissionLevel.WRITE)
    public ApiResponse<Announcement> create(@RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.create(body));
    }

    @PutMapping("/api/announcements/{id}")
    @RequirePerm(module = "NOTICE", level = PermissionLevel.WRITE)
    public ApiResponse<Announcement> update(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        return ApiResponse.ok(service.update(id, body));
    }

    @PostMapping("/api/announcements/{id}/publish")
    @RequirePerm(module = "NOTICE", level = PermissionLevel.WRITE)
    public ApiResponse<Announcement> publish(@PathVariable Long id) {
        return ApiResponse.ok(service.publish(id));
    }

    @PostMapping("/api/announcements/{id}/pin")
    @RequirePerm(module = "NOTICE", level = PermissionLevel.WRITE)
    public ApiResponse<Announcement> pin(@PathVariable Long id) {
        return ApiResponse.ok(service.togglePin(id));
    }

    @DeleteMapping("/api/announcements/{id}")
    @RequirePerm(module = "NOTICE", level = PermissionLevel.WRITE)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        repo.deleteById(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/api/notifications")
    public ApiResponse<List<Notification>> notifications(@RequestParam(defaultValue = "false") boolean unreadOnly) {
        SessionUser user = UserContext.require();
        return ApiResponse.ok(service.myNotifications(user.getUserId(), unreadOnly));
    }

    @GetMapping("/api/notifications/unread-count")
    public ApiResponse<Long> unread() {
        return ApiResponse.ok(service.unreadCount(UserContext.require().getUserId()));
    }

    @PostMapping("/api/notifications/{id}/read")
    public ApiResponse<Void> read(@PathVariable Long id) {
        service.markRead(UserContext.require().getUserId(), id);
        return ApiResponse.ok(null);
    }

    @PostMapping("/api/notifications/read-all")
    public ApiResponse<Integer> readAll() {
        return ApiResponse.ok(service.markAllRead(UserContext.require().getUserId()));
    }

    @GetMapping("/api/todos")
    public ApiResponse<Map<String, Object>> todos() {
        SessionUser user = UserContext.require();
        return ApiResponse.ok(service.todos(user.getUserId(), user.getMemberId(), user.getRole().name()));
    }
}
