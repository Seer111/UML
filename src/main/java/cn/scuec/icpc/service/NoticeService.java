package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.Params;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
import cn.scuec.icpc.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class NoticeService {

    private final AnnouncementRepository announcementRepo;
    private final NotificationRepository notificationRepo;
    private final MemberRepository memberRepo;
    private final UserAccountRepository userRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final MembershipApplicationRepository applicationRepo;
    private final FinanceRecordRepository financeRepo;
    private final ActivityRepository activityRepo;
    private final ContestRegistrationRepository registrationRepo;
    private final TrainingTaskRepository taskRepo;
    private final TrainingCheckinRepository checkinRepo;

    @Transactional
    public Announcement create(Map<String, Object> body) {
        String title = Params.str(body, "title");
        if (title == null || title.isBlank()) throw new BusinessException("公告标题不能为空");
        Announcement a = new Announcement();
        a.setTitle(title);
        a.setContent(Params.str(body, "content"));
        a.setSummary(Params.str(body, "summary"));
        a.setCategory(Params.str(body, "category", "SYSTEM"));
        a.setScope(Params.str(body, "scope", "ALL"));
        a.setScopeValue(Params.str(body, "scopeValue"));
        a.setPinned(Params.bool(body, "pinned"));
        a.setPublisher(UserContext.get() == null ? "system" : UserContext.get().getRealName());
        LocalDateTime publishAt = Params.dt(body, "publishAt");
        if (Params.bool(body, "publishNow") || publishAt == null || !publishAt.isAfter(LocalDateTime.now())) {
            a.setStatus("PUBLISHED");
            a.setPublishAt(publishAt == null ? LocalDateTime.now() : publishAt);
            a.setId(announcementRepo.save(a).getId());
            distribute(a);
            return a;
        }
        a.setStatus("SCHEDULED");
        a.setPublishAt(publishAt);
        return announcementRepo.save(a);
    }

    @Transactional
    public Announcement update(Long id, Map<String, Object> body) {
        Announcement a = announcementRepo.findById(id).orElseThrow(() -> new BusinessException("公告不存在"));
        if (body.containsKey("title")) a.setTitle(Params.str(body, "title"));
        if (body.containsKey("content")) a.setContent(Params.str(body, "content"));
        if (body.containsKey("summary")) a.setSummary(Params.str(body, "summary"));
        if (body.containsKey("category")) a.setCategory(Params.str(body, "category"));
        if (body.containsKey("scope")) a.setScope(Params.str(body, "scope"));
        if (body.containsKey("scopeValue")) a.setScopeValue(Params.str(body, "scopeValue"));
        if (body.containsKey("pinned")) a.setPinned(Params.bool(body, "pinned"));
        if (body.containsKey("publishAt")) a.setPublishAt(Params.dt(body, "publishAt"));
        return announcementRepo.save(a);
    }

    @Transactional
    public Announcement publish(Long id) {
        Announcement a = announcementRepo.findById(id).orElseThrow(() -> new BusinessException("公告不存在"));
        a.setStatus("PUBLISHED");
        if (a.getPublishAt() == null || a.getPublishAt().isAfter(LocalDateTime.now())) {
            a.setPublishAt(LocalDateTime.now());
        }
        announcementRepo.save(a);
        distribute(a);
        return a;
    }

    @Transactional
    public Announcement togglePin(Long id) {
        Announcement a = announcementRepo.findById(id).orElseThrow(() -> new BusinessException("公告不存在"));
        a.setPinned(!Boolean.TRUE.equals(a.getPinned()));
        return announcementRepo.save(a);
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void publishScheduled() {
        for (Announcement a : announcementRepo.findByStatus("SCHEDULED")) {
            if (a.getPublishAt() != null && !a.getPublishAt().isAfter(LocalDateTime.now())) {
                a.setStatus("PUBLISHED");
                announcementRepo.save(a);
                distribute(a);
            }
        }
    }

    public void distribute(Announcement a) {
        List<Member> targets = resolveTargets(a);
        for (Member m : targets) {
            for (UserAccount u : userRepo.findByMemberId(m.getId())) {
                Notification n = new Notification();
                n.setRecipientId(u.getId());
                n.setRecipientName(u.getRealName());
                n.setTitle("【公告】" + a.getTitle());
                n.setContent(a.getSummary() == null ? a.getTitle() : a.getSummary());
                n.setType("ANNOUNCEMENT");
                n.setBizType("ANNOUNCEMENT");
                n.setBizId(a.getId());
                notificationRepo.save(n);
            }
        }
    }

    private List<Member> resolveTargets(Announcement a) {
        String scope = a.getScope() == null ? "ALL" : a.getScope();
        List<Member> all = memberRepo.findAll();
        return switch (scope) {
            case "DEPARTMENT" -> {
                Long deptId = a.getScopeValue() == null ? null : Long.valueOf(a.getScopeValue());
                yield all.stream().filter(m -> deptId != null && deptId.equals(m.getDepartmentId())).toList();
            }
            case "TEAM" -> {
                Long teamId = a.getScopeValue() == null ? null : Long.valueOf(a.getScopeValue());
                List<Long> ids = teamMemberRepo.findByTeamId(teamId).stream()
                        .filter(t -> t.getLeaveDate() == null).map(TeamMember::getMemberId).toList();
                yield all.stream().filter(m -> ids.contains(m.getId())).toList();
            }
            case "MEMBER" -> {
                Long memberId = a.getScopeValue() == null ? null : Long.valueOf(a.getScopeValue());
                yield all.stream().filter(m -> m.getId().equals(memberId)).toList();
            }
            case "TYPE" -> all.stream().filter(m -> a.getScopeValue() != null
                    && a.getScopeValue().equals(m.getMemberType())).toList();
            default -> all.stream().filter(m -> "ACTIVE".equals(m.getStatus())).toList();
        };
    }

    public List<Notification> myNotifications(Long userId, boolean unreadOnly) {
        if (unreadOnly) return notificationRepo.findByRecipientIdAndReadFlagFalse(userId);
        return notificationRepo.findByRecipientIdOrderByCreatedAtDesc(userId);
    }

    public long unreadCount(Long userId) {
        return notificationRepo.countByRecipientIdAndReadFlagFalse(userId);
    }

    @Transactional
    public void markRead(Long userId, Long id) {
        Notification n = notificationRepo.findById(id).orElseThrow(() -> new BusinessException("消息不存在"));
        if (!userId.equals(n.getRecipientId())) throw new BusinessException("无权操作该消息");
        n.setReadFlag(true);
        n.setReadAt(LocalDateTime.now());
        notificationRepo.save(n);
    }

    @Transactional
    public int markAllRead(Long userId) {
        List<Notification> list = notificationRepo.findByRecipientIdAndReadFlagFalse(userId);
        for (Notification n : list) {
            n.setReadFlag(true);
            n.setReadAt(LocalDateTime.now());
            notificationRepo.save(n);
        }
        return list.size();
    }

    public Map<String, Object> todos(Long userId, Long memberId, String role) {
        Map<String, Object> out = new LinkedHashMap<>();
        if (List.of("ADMIN", "PRESIDENT", "VICE_PRESIDENT", "MINISTER", "DEPUTY_MINISTER").contains(role)) {
            out.put("pendingApplications", applicationRepo.findAll().stream()
                    .filter(x -> "SUBMITTED".equals(x.getStatus()) || "INTERVIEW".equals(x.getStatus())).count());
            out.put("pendingFinance", financeRepo.findAll().stream()
                    .filter(x -> "PENDING".equals(x.getApprovalStatus())).count());
            out.put("pendingActivities", activityRepo.findAll().stream()
                    .filter(x -> "PENDING".equals(x.getStatus())).count());
            out.put("pendingRegistrations", registrationRepo.findAll().stream()
                    .filter(x -> "SUBMITTED".equals(x.getStatus())).count());
        }
        if (memberId != null) {
            long open = taskRepo.findAll().stream()
                    .filter(t -> "OPEN".equals(t.getStatus()))
                    .filter(t -> t.getDeadline() == null || t.getDeadline().isAfter(LocalDateTime.now()))
                    .count();
            out.put("openTasks", open);
            out.put("myUnread", unreadCount(userId));
        }
        out.put("pendingAnnouncements", announcementRepo.findByStatus("DRAFT").size()
                + announcementRepo.findByStatus("SCHEDULED").size());
        return out;
    }
}
