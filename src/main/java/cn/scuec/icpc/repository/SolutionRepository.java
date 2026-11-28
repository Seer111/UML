package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Solution;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SolutionRepository extends BaseRepository<Solution> {
    List<Solution> findByProblemId(Long problemId);
}
