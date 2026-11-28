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
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ElectionService {

    private final ElectionRepository repo;
    private final ElectionCandidateRepository candidateRepo;
    private final ElectionVoteRepository voteRepo;
    private final MemberRepository memberRepo;
    private final NotifyService notify;

    @Transactional
    public Election create(Map<String, Object> body) {
        Election e = new Election();
        e.setTitle(Params.str(body, "title", "协会换届选举"));
        e.setType(Params.str(body, "type", "ELECTION"));
        e.setStartDate(Params.date(body, "startDate"));
        e.setEndDate(Params.date(body, "endDate"));
        e.setDescription(Params.str(body, "description"));
        e.setStatus("PREPARING");
        return repo.save(e);
    }

    @Transactional
    public ElectionCandidate addCandidate(Long electionId, Map<String, Object> body) {
        Election e = repo.findById(electionId).orElseThrow(() -> new BusinessException("选举不存在"));
        if ("FINISHED".equals(e.getStatus())) throw new BusinessException("选举已结束，不能新增候选人");
        Long memberId = Params.reqLng(body, "memberId", "候选人");
        Member m = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("候选人档案不存在"));
        for (ElectionCandidate c : candidateRepo.findByElectionIdOrderByVotesDesc(electionId)) {
            if (memberId.equals(c.getMemberId()) && Objects.equals(Params.str(body, "position"), c.getPosition())) {
                throw new BusinessException("该候选人已报名同一职位");
            }
        }
        ElectionCandidate c = new ElectionCandidate();
        c.setElectionId(electionId);
        c.setMemberId(memberId);
        c.setMemberName(m.getName());
        c.setPosition(Params.str(body, "position", "理事"));
        c.setStatement(Params.str(body, "statement"));
        c.setStatus("PENDING");
        c.setVotes(0);
        c.setVoteRate(0.0);
        return candidateRepo.save(c);
    }

    @Transactional
    public Election start(Long id) {
        Election e = repo.findById(id).orElseThrow(() -> new BusinessException("选举不存在"));
        if (candidateRepo.countByElectionId(id) == 0) throw new BusinessException("请先添加候选人");
        e.setStatus("VOTING");
        e.setTotalVoters((int) memberRepo.count());
        if (e.getStartDate() == null) e.setStartDate(LocalDate.now());
        if (e.getEndDate() == null) e.setEndDate(LocalDate.now().plusDays(7));
        return repo.save(e);
    }

    @Transactional
    public Map<String, Object> vote(Long electionId, Map<String, Object> body) {
        Election e = repo.findById(electionId).orElseThrow(() -> new BusinessException("选举不存在"));
        if (!"VOTING".equals(e.getStatus())) throw new BusinessException("当前不在投票阶段");
        LocalDate today = LocalDate.now();
        if (e.getStartDate() != null && today.isBefore(e.getStartDate())) throw new BusinessException("投票尚未开始");
        if (e.getEndDate() != null && today.isAfter(e.getEndDate())) throw new BusinessException("投票已截止");
        Long voterId = UserContext.get() == null ? null : UserContext.get().getMemberId();
        if (voterId == null) throw new BusinessException("当前账号未绑定会员档案，无投票权");
        Long candidateId = Params.reqLng(body, "candidateId", "候选人");
        ElectionCandidate c = candidateRepo.findById(candidateId).orElseThrow(() -> new BusinessException("候选人不存在"));
        if (!electionId.equals(c.getElectionId())) throw new BusinessException("候选人不属于本次选举");
        if (voteRepo.existsByElectionIdAndVoterMemberId(electionId, voterId)) {
            throw new BusinessException("每人仅有一次投票权，你已投票");
        }
        ElectionVote v = new ElectionVote();
        v.setElectionId(electionId);
        v.setVoterMemberId(voterId);
        v.setCandidateId(candidateId);
        voteRepo.save(v);
        c.setVotes(c.getVotes() == null ? 1 : c.getVotes() + 1);
        candidateRepo.save(c);
        e.setActualVoters(e.getActualVoters() == null ? 1 : e.getActualVoters() + 1);
        repo.save(e);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("candidateId", candidateId);
        out.put("candidateName", c.getMemberName());
        out.put("votes", c.getVotes());
        return out;
    }

    @Transactional
    public Map<String, Object> tally(Long id) {
        Election e = repo.findById(id).orElseThrow(() -> new BusinessException("选举不存在"));
        List<ElectionCandidate> candidates = candidateRepo.findByElectionIdOrderByVotesDesc(id);
        int voters = e.getActualVoters() == null ? 0 : e.getActualVoters();
        if (voters == 0) throw new BusinessException("尚无有效选票，无法统计");
        List<String> winners = new ArrayList<>();
        for (ElectionCandidate c : candidates) {
            double rate = (c.getVotes() == null ? 0 : c.getVotes()) * 100.0 / voters;
            c.setVoteRate(BigDecimal.valueOf(rate).setScale(1, RoundingMode.HALF_UP).doubleValue());
            c.setStatus(rate > 50 ? "ELECTED" : "FAILED");
            if (rate > 50) winners.add(c.getMemberName() + "（" + c.getPosition() + "）");
            candidateRepo.save(c);
        }
        e.setStatus("FINISHED");
        e.setResultNote(winners.isEmpty() ? "无候选人得票率超过 50%，需组织第二轮选举" : "当选：" + String.join("、", winners));
        repo.save(e);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("election", e);
        out.put("candidates", candidates);
        out.put("winners", winners);
        return out;
    }

    public Map<String, Object> detail(Long id) {
        Election e = repo.findById(id).orElseThrow(() -> new BusinessException("选举不存在"));
        List<ElectionCandidate> candidates = candidateRepo.findByElectionIdOrderByVotesDesc(id);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("election", e);
        out.put("candidates", candidates);
        out.put("votedCount", voteRepo.countByElectionId(id));
        return out;
    }
}
