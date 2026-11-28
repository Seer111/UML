package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Team;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TeamRepository extends BaseRepository<Team> {
    List<Team> findByStatus(String status);
    long countByStatus(String status);
}
