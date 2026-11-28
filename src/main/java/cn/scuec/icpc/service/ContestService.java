package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.Params;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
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
public class ContestService {

    private final ContestRepository contestRepo;
    private final ContestRegistrationRepository regRepo;
    private final ContestResultRepository resultRepo;
    private final XcpcRankingRepository rankingRepo;
    private final TeamRepository teamRepo;
    private final MemberRepository memberRepo;
    private final NotifyService notify;

    @Transactional
    public Contest create(Map<String, Object> body) {
        Contest c = new Contest();
        c.setName(Params.str(body, "name"));
        if (c.getName() == null || c.getName().isBlank()) throw new BusinessException("赛事名称不能为空");
        c.setCategory(Params.str(body, "category", "XCPC"));
        c.setStage(Params.str(body, "stage", "NETWORK"));
        c.setLevel(Params.str(body, "level", "PROVINCIAL"));
        c.setContestDate(Params.date(body, "contestDate"));
        c.setRegistrationDeadline(Params.date(body, "registrationDeadline"));
        c.setLocation(Params.str(body, "location"));
        c.setRules(Params.str(body, "rules"));
        c.setDescription(Params.str(body, "description"));
        c.setQuota(Params.integer(body, "quota"));
        c.setOrganizer(Params.str(body, "organizer", "ICPC 协会"));
        c.setFee(Params.dec(body, "fee"));
        c.setStatus("REGISTRATION");
        return contestRepo.save(c);
    }

    @Transactional
    public ContestRegistration register(Long contestId, Map<String, Object> body) {
        Contest c = contestRepo.findById(contestId).orElseThrow(() -> new BusinessException("赛事不存在"));
        if ("FINISHED".equals(c.getStatus()) || "CLOSED".equals(c.getStatus())) {
            throw new BusinessException("该赛事报名已关闭");
        }
        if (c.getRegistrationDeadline() != null && LocalDate.now().isAfter(c.getRegistrationDeadline())) {
            throw new BusinessException("报名已截止（" + c.getRegistrationDeadline() + "）");
        }
        Long memberId = Params.lng(body, "memberId");
        if (memberId == null && UserContext.get() != null) memberId = UserContext.get().getMemberId();
        if (memberId == null) throw new BusinessException("请选择报名成员");
        Member m = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        if (regRepo.existsByContestIdAndMemberId(contestId, memberId)) {
            throw new BusinessException("该成员已报名此项赛事");
        }
        Long teamId = Params.lng(body, "teamId");
        String teamName = Params.str(body, "teamName");
        if (teamId != null) {
            Team t = teamRepo.findById(teamId).orElseThrow(() -> new BusinessException("队伍不存在"));
            teamName = t.getName();
        }
        ContestRegistration r = new ContestRegistration();
        r.setContestId(contestId);
        r.setContestName(c.getName());
        r.setMemberId(memberId);
        r.setMemberName(m.getName());
        r.setTeamId(teamId);
        r.setTeamName(teamName);
        r.setGroupName(Params.str(body, "groupName"));
        r.setStatus("SUBMITTED");
        r.setRegisterTime(LocalDateTime.now());
        r.setNote(Params.str(body, "note"));
        regRepo.save(r);
        c.setRegistrationCount((c.getRegistrationCount() == null ? 0 : c.getRegistrationCount()) + 1);
        contestRepo.save(c);
        return r;
    }

    @Transactional
    public ContestRegistration review(Long registrationId, Map<String, Object> body) {
        ContestRegistration r = regRepo.findById(registrationId)
                .orElseThrow(() -> new BusinessException("报名记录不存在"));
        String decision = Params.str(body, "decision", "APPROVED");
        r.setStatus("APPROVED".equals(decision) ? "APPROVED" : "REJECTED");
        r.setReviewedBy(UserContext.get() == null ? "system" : UserContext.get().getRealName());
        r.setNote(Params.str(body, "note"));
        regRepo.save(r);
        notify.send(r.getMemberId(), r.getMemberName(),
                "赛事报名" + ("APPROVED".equals(decision) ? "已通过" : "未通过"),
                "赛事「" + r.getContestName() + "」报名结果：" + r.getStatus(), "CONTEST", "REGISTRATION", r.getId());
        return r;
    }

    @Transactional
    public ContestResult recordResult(Map<String, Object> body) {
        Long contestId = Params.reqLng(body, "contestId", "赛事");
        Contest c = contestRepo.findById(contestId).orElseThrow(() -> new BusinessException("赛事不存在"));
        ContestResult r = new ContestResult();
        r.setContestId(contestId);
        r.setContestName(c.getName());
        r.setTeamId(Params.lng(body, "teamId"));
        r.setTeamName(Params.str(body, "teamName"));
        r.setMemberId(Params.lng(body, "memberId"));
        r.setMemberName(Params.str(body, "memberName"));
        r.setRankNo(Params.integer(body, "rankNo"));
        r.setAward(Params.str(body, "award"));
        r.setScore(Params.dec(body, "score"));
        r.setSolvedCount(Params.intOr(body, "solvedCount", 0));
        r.setIsTeam(Params.bool(body, "isTeam"));
        r.setNote(Params.str(body, "note"));
        resultRepo.save(r);
        return r;
    }

    @Transactional
    public List<XcpcRanking> computeXcpcRanking(String season) {
        if (season == null || season.isBlank()) throw new BusinessException("赛季不能为空");
        List<XcpcRanking> rows = rankingRepo.findBySeasonOrderByOverallRankAsc(season);
        if (rows.isEmpty()) throw new BusinessException("该赛季暂无排名数据，请先录入三场网络预选赛成绩");
        for (XcpcRanking r : rows) {
            List<Integer> icpcRanks = new ArrayList<>();
            if (r.getIcpcRank1() != null && r.getIcpcRank1() > 0) icpcRanks.add(r.getIcpcRank1());
            if (r.getIcpcRank2() != null && r.getIcpcRank2() > 0) icpcRanks.add(r.getIcpcRank2());
            if (!icpcRanks.isEmpty()) {
                double cross = icpcRanks.stream().mapToInt(Integer::intValue).average().orElse(0);
                r.setIcpcCrossRank((int) Math.round(cross));
            }
            List<Integer> all = new ArrayList<>();
            if (r.getIcpcCrossRank() != null && r.getIcpcCrossRank() > 0) {
                all.add(r.getIcpcCrossRank());
                all.add(r.getIcpcCrossRank());
            }
            if (r.getCcpcRank() != null && r.getCcpcRank() > 0) all.add(r.getCcpcRank());
            if (!all.isEmpty()) {
                r.setOverallRank((int) Math.round(all.stream().mapToInt(Integer::intValue).average().orElse(0)));
            }
        }
        rows.sort(Comparator.comparing(XcpcRanking::getOverallRank, Comparator.nullsLast(Comparator.naturalOrder())));
        int rank = 1;
        for (XcpcRanking r : rows) {
            r.setOverallRank(r.getOverallRank() == null ? rank : r.getOverallRank());
            rankingRepo.save(r);
            rank++;
        }
        return rankingRepo.findBySeasonOrderByOverallRankAsc(season);
    }

    @Transactional
    public List<XcpcRanking> assignStation(String season, int quota) {
        List<XcpcRanking> rows = computeXcpcRanking(season);
        for (int i = 0; i < rows.size(); i++) {
            XcpcRanking r = rows.get(i);
            if (i < quota) {
                if (r.getSelectedStation() == null || r.getSelectedStation().isBlank()) {
                    r.setSelectedStation("赛站名额已分配");
                }
            }
            rankingRepo.save(r);
        }
        return rows;
    }
}
