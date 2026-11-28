package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.DictItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DictItemRepository extends BaseRepository<DictItem> {
    List<DictItem> findByTypeOrderBySortOrderAsc(String type);
    List<DictItem> findByTypeAndEnabledTrueOrderBySortOrderAsc(String type);
}
