package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.TrainingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainingTaskRepository extends BaseRepository<TrainingTask> {
    List<TrainingTask> findByPlanId(Long planId);
    long countByStatus(String status);
    List<TrainingTask> findByStatusOrderByDeadlineAsc(String status);
}
