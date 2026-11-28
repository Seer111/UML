package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.KnowledgePoint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface KnowledgePointRepository extends BaseRepository<KnowledgePoint> {
    List<KnowledgePoint> findByParentIdOrderBySortOrderAsc(Long parentId);
    List<KnowledgePoint> findAllByOrderBySortOrderAsc();
}
