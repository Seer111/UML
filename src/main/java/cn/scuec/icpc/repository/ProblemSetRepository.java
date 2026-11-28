package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ProblemSet;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProblemSetRepository extends BaseRepository<ProblemSet> {
    List<ProblemSet> findByStatus(String status);
}
