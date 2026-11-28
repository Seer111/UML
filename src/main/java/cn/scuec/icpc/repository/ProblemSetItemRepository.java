package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ProblemSetItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProblemSetItemRepository extends BaseRepository<ProblemSetItem> {
    List<ProblemSetItem> findByProblemSetIdOrderBySortOrderAsc(Long problemSetId);
    void deleteByProblemSetId(Long problemSetId);
    long countByProblemSetId(Long problemSetId);
}
