package cn.scuec.icpc.service;

import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.Params;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepo;
    private final TeamMemberRepository teamMemberRepo;
    private final MemberRepository memberRepo;
    private final AbilityAssessmentRepository assessmentRepo;
    private final SimulationMatchRepository matchRepo;
    private final NotifyService notify;

    @Transactional
    public Team create(Map<String, Object> body) {
        List<Long> ids = ids(body.get("memberIds"));
        if (ids.size() != 3) throw new BusinessException("XCPC 队伍须由 3 名成员组成");
        if (new HashSet<>(ids).size() != 3) throw new BusinessException("队伍成员不能重复");
        List<Member> members = new ArrayList<>();
        for (Long id : ids) {
            Member m = memberRepo.findById(id).orElseThrow(() -> new BusinessException("成员不存在：" + id));
            if (!"ACTIVE".equals(m.getStatus())) throw new BusinessException(m.getName() + " 当前不在正常会员状态");
            for (TeamMember tm : teamMemberRepo.findByMemberId(id)) {
                if (tm.getLeaveDate() == null) throw new BusinessException(m.getName() + " 已在其他队伍中");
            }
            members.add(m);
        }
        Team t = new Team();
        t.setName(Params.str(body, "name", members.get(0).getName() + "队"));
        t.setCaptainId(members.get(0).getId());
        t.setCaptainName(members.get(0).getName());
        t.setTargetContest(Params.str(body, "targetContest", "XCPC"));
        t.setStatus("FORMING");
        java.time.LocalDate formed = Params.date(body, "formedDate");
        t.setFormedDate(formed != null ? formed : LocalDate.now());
        t.setNote(Params.str(body, "note"));
        t.setMemberCount(3);
        t.setAvgScore(avgScore(ids));
        t.setPublished(false);
        teamRepo.save(t);
        for (int i = 0; i < ids.size(); i++) {
            TeamMember tm = new TeamMember();
            tm.setTeamId(t.getId());
            tm.setMemberId(ids.get(i));
            tm.setMemberName(members.get(i).getName());
            tm.setRoleInTeam(i == 0 ? "CAPTAIN" : "MEMBER");
            tm.setJoinDate(t.getFormedDate());
            teamMemberRepo.save(tm);
        }
        return t;
    }

    @Transactional
    public Team adjust(Long teamId, Map<String, Object> body) {
        Team t = teamRepo.findById(teamId).orElseThrow(() -> new BusinessException("队伍不存在"));
        String op = Params.str(body, "op", Params.str(body, "action", "ADD"));
        Long memberId = Params.reqLng(body, "memberId", "成员");
        List<TeamMember> current = teamMemberRepo.findByTeamId(teamId).stream()
                .filter(x -> x.getLeaveDate() == null).toList();
        if ("ADD".equalsIgnoreCase(op)) {
            if (current.size() >= 3) throw new BusinessException("队伍已满 3 人，需先移除成员");
            for (TeamMember tm : teamMemberRepo.findByMemberId(memberId)) {
                if (tm.getLeaveDate() == null && !teamId.equals(tm.getTeamId())) {
                    throw new BusinessException("该成员已在其他队伍中");
                }
            }
            if (current.stream().anyMatch(x -> memberId.equals(x.getMemberId()))) {
                throw new BusinessException("该成员已在队伍中");
            }
            Member m = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("成员不存在"));
            TeamMember tm = teamMemberRepo.findByTeamId(teamId).stream()
                    .filter(x -> memberId.equals(x.getMemberId())).findFirst().orElse(null);
            if (tm == null) {
                tm = new TeamMember();
                tm.setTeamId(teamId);
                tm.setMemberId(memberId);
                tm.setMemberName(m.getName());
                tm.setRoleInTeam("MEMBER");
            }
            tm.setLeaveDate(null);
            tm.setJoinDate(LocalDate.now());
            teamMemberRepo.save(tm);
        } else if ("REMOVE".equalsIgnoreCase(op)) {
            TeamMember target = current.stream().filter(x -> memberId.equals(x.getMemberId())).findFirst()
                    .orElseThrow(() -> new BusinessException("该成员不在队伍中"));
            target.setLeaveDate(LocalDate.now());
            teamMemberRepo.save(target);
            if (memberId.equals(t.getCaptainId())) {
                current.stream().filter(x -> !memberId.equals(x.getMemberId())).findFirst().ifPresent(next -> {
                    t.setCaptainId(next.getMemberId());
                    t.setCaptainName(next.getMemberName());
                });
            }
            notify.send(memberId, target.getMemberName(), "队伍调整通知",
                    "你已离开队伍「" + t.getName() + "」，调整记录已留痕。", "TEAM", "ADJUST", teamId);
        } else {
            throw new BusinessException("未知操作：" + op);
        }
        long count = teamMemberRepo.findByTeamId(teamId).stream().filter(x -> x.getLeaveDate() == null).count();
        t.setMemberCount((int) count);
        t.setAvgScore(avgScore(teamMemberRepo.findByTeamId(teamId).stream()
                .filter(x -> x.getLeaveDate() == null).map(TeamMember::getMemberId).toList()));
        return teamRepo.save(t);
    }

    @Transactional
    public AbilityAssessment assess(Map<String, Object> body) {
        Long memberId = Params.reqLng(body, "memberId", "会员");
        Member m = memberRepo.findById(memberId).orElseThrow(() -> new BusinessException("会员不存在"));
        AbilityAssessment a = new AbilityAssessment();
        a.setMemberId(memberId);
        a.setMemberName(m.getName());
        a.setAssessDate(Params.date(body, "assessDate") == null ? LocalDate.now() : Params.date(body, "assessDate"));
        a.setAlgorithm(clamp(Params.intOr(body, "algorithm", 5)));
        a.setDataStructure(clamp(Params.intOr(body, "dataStructure", 5)));
        a.setCoding(clamp(Params.intOr(body, "coding", 5)));
        a.setThinking(clamp(Params.intOr(body, "thinking", 5)));
        a.setCollaboration(clamp(Params.intOr(body, "collaboration", 5)));
        BigDecimal avg = BigDecimal.valueOf((a.getAlgorithm() + a.getDataStructure() + a.getCoding()
                + a.getThinking() + a.getCollaboration()) / 5.0).setScale(1, RoundingMode.HALF_UP);
        a.setTotalScore(avg);
        a.setReport(Params.str(body, "report"));
        a.setAssessor(Params.str(body, "assessor"));
        assessmentRepo.save(a);
        for (TeamMember tm : teamMemberRepo.findByMemberId(memberId)) {
            if (tm.getLeaveDate() == null) {
                teamRepo.findById(tm.getTeamId()).ifPresent(t -> {
                    t.setAvgScore(avgScore(teamMemberRepo.findByTeamId(t.getId()).stream()
                            .filter(x -> x.getLeaveDate() == null).map(TeamMember::getMemberId).toList()));
                    teamRepo.save(t);
                });
            }
        }
        return a;
    }

    @Transactional
    public Team publish(Long teamId) {
        Team t = teamRepo.findById(teamId).orElseThrow(() -> new BusinessException("队伍不存在"));
        long count = teamMemberRepo.findByTeamId(teamId).stream().filter(x -> x.getLeaveDate() == null).count();
        if (count != 3) throw new BusinessException("队伍满 3 人后方可公示");
        t.setPublished(true);
        t.setStatus("ACTIVE");
        return teamRepo.save(t);
    }

    public Map<String, Object> detail(Long teamId) {
        Team t = teamRepo.findById(teamId).orElseThrow(() -> new BusinessException("队伍不存在"));
        List<TeamMember> members = teamMemberRepo.findByTeamId(teamId).stream()
                .filter(x -> x.getLeaveDate() == null).toList();
        List<Map<String, Object>> rows = new ArrayList<>();
        for (TeamMember tm : members) {
            AbilityAssessment a = assessmentRepo.findTopByMemberIdOrderByAssessDateDesc(tm.getMemberId()).orElse(null);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("teamMember", tm);
            row.put("assessment", a);
            rows.add(row);
        }
        List<SimulationMatch> matches = matchRepo.findByTeamId(teamId);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("team", t);
        out.put("members", rows);
        out.put("matchCount", matches.size());
        out.put("matches", matches);
        return out;
    }

    public List<Map<String, Object>> suggestions(Map<String, Object> body) {
        List<Long> candidateIds = ids(body.get("memberIds"));
        if (candidateIds.isEmpty()) {
            candidateIds = memberRepo.findAll().stream().filter(m -> "ACTIVE".equals(m.getStatus()))
                    .limit(9).map(Member::getId).toList();
        }
        candidateIds = candidateIds.stream().limit(9).toList();
        Map<Long, AbilityAssessment> latest = new LinkedHashMap<>();
        Map<Long, Member> members = new LinkedHashMap<>();
        for (Long id : candidateIds) {
            memberRepo.findById(id).ifPresent(m -> {
                members.put(id, m);
                assessmentRepo.findTopByMemberIdOrderByAssessDateDesc(id).ifPresent(a -> latest.put(id, a));
            });
        }
        List<Long> ids = new ArrayList<>(members.keySet());
        List<Map<String, Object>> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                for (int k = j + 1; k < ids.size(); k++) {
                    List<Long> trio = List.of(ids.get(i), ids.get(j), ids.get(k));
                    Map<String, Object> row = scoreTrio(trio, members, latest);
                    result.add(row);
                }
            }
        }
        result.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));
        return result.stream().limit(5).toList();
    }

    private Map<String, Object> scoreTrio(List<Long> trio, Map<Long, Member> members, Map<Long, AbilityAssessment> latest) {
        String[] dims = {"algorithm", "dataStructure", "coding", "thinking", "collaboration"};
        Map<String, Integer> maxDims = new LinkedHashMap<>();
        Map<String, Integer> minDims = new LinkedHashMap<>();
        for (String d : dims) {
            int max = 0, min = 10;
            for (Long id : trio) {
                AbilityAssessment a = latest.get(id);
                int v = a == null ? 5 : switch (d) {
                    case "algorithm" -> a.getAlgorithm();
                    case "dataStructure" -> a.getDataStructure();
                    case "coding" -> a.getCoding();
                    case "thinking" -> a.getThinking();
                    default -> a.getCollaboration();
                };
                max = Math.max(max, v);
                min = Math.min(min, v);
            }
            maxDims.put(d, max);
            minDims.put(d, min);
        }
        double coverage = maxDims.values().stream().mapToInt(Integer::intValue).sum() / 5.0;
        double uniqueness = 0;
        for (String d : dims) uniqueness += (maxDims.get(d) - minDims.get(d)) * 0.6;
        double score = coverage * 10 - uniqueness;
        List<Map<String, Object>> memberRows = new ArrayList<>();
        for (Long id : trio) {
            Member m = members.get(id);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("memberId", id);
            row.put("name", m == null ? "?" : m.getName());
            row.put("assessment", latest.get(id));
            memberRows.add(row);
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("members", memberRows);
        out.put("coverage", BigDecimal.valueOf(coverage).setScale(1, RoundingMode.HALF_UP));
        out.put("score", BigDecimal.valueOf(score).setScale(1, RoundingMode.HALF_UP).doubleValue());
        out.put("comment", coverage >= 6 ? "能力覆盖较好，建议优先考虑" : "能力覆盖偏弱，建议补强薄弱维度");
        return out;
    }

    private BigDecimal avgScore(List<Long> ids) {
        List<BigDecimal> scores = new ArrayList<>();
        for (Long id : ids) {
            assessmentRepo.findTopByMemberIdOrderByAssessDateDesc(id).ifPresent(a -> {
                if (a.getTotalScore() != null) scores.add(a.getTotalScore());
            });
        }
        if (scores.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = scores.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(scores.size()), 1, RoundingMode.HALF_UP);
    }

    private int clamp(int v) { return Math.max(1, Math.min(10, v)); }

    private List<Long> ids(Object raw) {
        List<Long> out = new ArrayList<>();
        if (raw instanceof List<?> list) {
            for (Object o : list) {
                if (o == null) continue;
                try { out.add(Long.valueOf(String.valueOf(o))); } catch (Exception ignored) {}
            }
        }
        return out;
    }
}
