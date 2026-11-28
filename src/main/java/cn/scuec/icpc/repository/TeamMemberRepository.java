package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TeamMemberRepository extends BaseRepository<TeamMember> {
    List<TeamMember> findByTeamId(Long teamId);
    List<TeamMember> findByMemberId(Long memberId);
    boolean existsByTeamIdAndMemberId(Long teamId, Long memberId);
    long countByTeamId(Long teamId);
}
