package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.TrainingCamp;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TrainingCampRepository extends BaseRepository<TrainingCamp> {
    List<TrainingCamp> findByYearOrderByStartDateDesc(Integer year);
}
