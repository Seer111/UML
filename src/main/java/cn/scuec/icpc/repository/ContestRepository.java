package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Contest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContestRepository extends BaseRepository<Contest> {
    List<Contest> findByCategory(String category);
    long countByCategory(String category);
    long countByStatus(String status);
}
