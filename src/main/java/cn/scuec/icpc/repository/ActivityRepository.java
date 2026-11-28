package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityRepository extends BaseRepository<Activity> {
    long countByStatus(String status);
    List<Activity> findByStatusOrderByStartTimeDesc(String status);
}
