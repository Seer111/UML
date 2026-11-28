package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.TrainingPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainingPlanRepository extends BaseRepository<TrainingPlan> {
    List<TrainingPlan> findByStatus(String status);
    List<TrainingPlan> findByTerm(String term);
}
