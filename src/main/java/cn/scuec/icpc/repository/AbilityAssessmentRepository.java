package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.AbilityAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface AbilityAssessmentRepository extends BaseRepository<AbilityAssessment> {
    List<AbilityAssessment> findByMemberIdOrderByAssessDateDesc(Long memberId);
    Optional<AbilityAssessment> findTopByMemberIdOrderByAssessDateDesc(Long memberId);
}
