package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Election;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ElectionRepository extends BaseRepository<Election> {
    List<Election> findByStatus(String status);
}
