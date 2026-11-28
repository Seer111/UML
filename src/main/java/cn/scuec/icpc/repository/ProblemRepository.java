package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends BaseRepository<Problem> {
    long countByDifficulty(String difficulty);
    long countByKnowledgePointId(Long knowledgePointId);
}
