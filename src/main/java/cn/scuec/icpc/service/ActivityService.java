package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.Params;
import cn.scuec.icpc.entity.Activity;
import cn.scuec.icpc.entity.ActivitySignup;
import cn.scuec.icpc.entity.Member;
import cn.scuec.icpc.repository.ActivityRepository;
import cn.scuec.icpc.repository.ActivitySignupRepository;
import cn.scuec.icpc.repository.MemberRepository;
import cn.scuec.icpc.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository repo;
    private final ActivitySignupRepository signupRepo;
    private final MemberRepository memberRepo;
    private final NotifyService notify;

    @Transactional
    public Activity create(Map<String, Object> body) {
        Activity a = new Activity();
        a.setTitle(Params.str(body, "title"));
        if (a.getTitle() == null || a.getTitle().isBlank()) throw new BusinessException("活动名称不能为空");
        a.setType(Params.str(body, "type", "OTHER"));
        a.setStartTime(Params.dt(body, "startTime"));
        a.setEndTime(Params.dt(body, "endTime"));
        a.setLocation(Params.str(body, "location"));
        a.setOrganizer(Params.str(body, "organizer",
                UserContext.get() == null ? "协会" : UserContext.get().getRealName()));
        a.setBudget(Params.dec(body, "budget"));
        a.setPlanContent(Params.str(body, "planContent"));
        a.setSafetyPlan(Params.str(body, "safetyPlan"));
        a.setStatus("DRAFT");
        a.setSignupCount(0);
        return repo.save(a);
    }

    @Transactional
    public Activity submit(Long id) {
        Activity a = repo.findById(id).orElseThrow(() -> new BusinessException("活动不存在"));
        if (!"DRAFT".equals(a.getStatus())) throw new BusinessException("仅草稿活动可提交审批");
        a.setStatus("PENDING");
        return repo.save(a);
    }

    @Transactional
    public Activity approve(Long id, Map<String, Object> body) {
        Activity a = repo.findById(id).orElseThrow(() -> new BusinessException("活动不存在"));
        if (!"PENDING".equals(a.getStatus())) throw new BusinessException("该活动不在待审批状态");
        String decision = Params.str(body, "decision", "APPROVED");
        a.setStatus("APPROVED".equals(decision) ? "APPROVED" : "REJECTED");
        a.setApprovalNote(Params.str(body, "approvalNote"));
        return repo.save(a);
    }

    @Transactional
    public ActivitySignup signup(Long activityId) {
        Activity a = repo.findById(activityId).orElseThrow(() -> new BusinessException("活动不存在"));
        if (!"APPROVED".equals(a.getStatus()) && !"ONGOING".equals(a.getStatus())) {
            throw new BusinessException("该活动尚未开放报名");
        }
        Long memberId = requireMemberId();
        if (signupRepo.existsByActivityIdAndMemberId(activityId, memberId)) {
            throw new BusinessException("你已报名该活动");
        }
        Member m = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员档案不存在"));
        ActivitySignup s = new ActivitySignup();
        s.setActivityId(activityId);
        s.setMemberId(memberId);
        s.setMemberName(m.getName());
        s.setSignedIn(false);
        s.setNote(Params.str(Collections.emptyMap(), "note"));
        signupRepo.save(s);
        a.setSignupCount(a.getSignupCount() == null ? 1 : a.getSignupCount() + 1);
        repo.save(a);
        return s;
    }

    @Transactional
    public ActivitySignup signin(Long signupId) {
        ActivitySignup s = signupRepo.findById(signupId).orElseThrow(() -> new BusinessException("报名记录不存在"));
        if (Boolean.TRUE.equals(s.getSignedIn())) throw new BusinessException("该成员已签到");
        s.setSignedIn(true);
        s.setSignInTime(LocalDateTime.now());
        return signupRepo.save(s);
    }

    @Transactional
    public Activity finish(Long id, Map<String, Object> body) {
        Activity a = repo.findById(id).orElseThrow(() -> new BusinessException("活动不存在"));
        String summary = Params.str(body, "summary");
        if (summary == null || summary.isBlank()) throw new BusinessException("活动总结不能为空");
        if (a.getEndTime() != null) {
            LocalDate deadline = a.getEndTime().toLocalDate().plusDays(3);
            if (LocalDate.now().isAfter(deadline) && !Params.bool(body, "force")) {
                throw new BusinessException("活动结束已超过 3 个自然日（截止 " + deadline + "），请说明逾期原因或使用强制提交");
            }
        }
        a.setSummary(summary);
        a.setSummaryDate(LocalDate.now());
        a.setFeedback(Params.str(body, "feedback"));
        a.setStatus("FINISHED");
        return repo.save(a);
    }

    @Transactional
    public Activity cancel(Long id) {
        Activity a = repo.findById(id).orElseThrow(() -> new BusinessException("活动不存在"));
        a.setStatus("CANCELLED");
        return repo.save(a);
    }

    public Map<String, Object> detail(Long id) {
        Activity a = repo.findById(id).orElseThrow(() -> new BusinessException("活动不存在"));
        List<ActivitySignup> signups = signupRepo.findByActivityId(id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("activity", a);
        out.put("signups", signups);
        out.put("signedInCount", signups.stream().filter(s -> Boolean.TRUE.equals(s.getSignedIn())).count());
        return out;
    }

    public List<ActivitySignup> mySignups() {
        Long memberId = UserContext.get() == null ? null : UserContext.get().getMemberId();
        if (memberId == null) return List.of();
        return signupRepo.findAll().stream().filter(s -> memberId.equals(s.getMemberId())).toList();
    }

    @Transactional
    public Activity update(Long id, Map<String, Object> body) {
        Activity a = repo.findById(id).orElseThrow(() -> new BusinessException("活动不存在"));
        if (!"DRAFT".equals(a.getStatus())) throw new BusinessException("仅草稿活动可编辑");
        if (body.containsKey("title")) a.setTitle(Params.str(body, "title"));
        if (body.containsKey("type")) a.setType(Params.str(body, "type"));
        if (body.containsKey("startTime")) a.setStartTime(Params.dt(body, "startTime"));
        if (body.containsKey("endTime")) a.setEndTime(Params.dt(body, "endTime"));
        if (body.containsKey("location")) a.setLocation(Params.str(body, "location"));
        if (body.containsKey("budget")) a.setBudget(Params.dec(body, "budget"));
        if (body.containsKey("planContent")) a.setPlanContent(Params.str(body, "planContent"));
        if (body.containsKey("safetyPlan")) a.setSafetyPlan(Params.str(body, "safetyPlan"));
        return repo.save(a);
    }

    private Long requireMemberId() {
        Long memberId = UserContext.get() == null ? null : UserContext.get().getMemberId();
        if (memberId == null) throw new BusinessException("当前账号未绑定会员档案，无法报名");
        return memberId;
    }
}
