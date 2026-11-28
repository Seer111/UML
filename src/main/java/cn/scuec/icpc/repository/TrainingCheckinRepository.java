package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.TrainingCheckin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface TrainingCheckinRepository extends BaseRepository<TrainingCheckin> {
    List<TrainingCheckin> findByTaskId(Long taskId);
    List<TrainingCheckin> findByMemberId(Long memberId);
    long countByTaskIdAndStatus(Long taskId, String status);
    long countByMemberIdAndStatus(Long memberId, String status);
    Optional<TrainingCheckin> findByTaskIdAndMemberId(Long taskId, Long memberId);
}
