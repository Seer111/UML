package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.CampSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CampScheduleRepository extends BaseRepository<CampSchedule> {
    List<CampSchedule> findByCampIdOrderByScheduleDateAsc(Long campId);
}
