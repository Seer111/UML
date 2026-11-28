package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.RewardPunishment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RewardPunishmentRepository extends BaseRepository<RewardPunishment> {
    List<RewardPunishment> findByMemberIdOrderByDecisionDateDesc(Long memberId);
    long countByType(String type);
}
