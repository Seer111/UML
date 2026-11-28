package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.PolicyDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PolicyDocumentRepository extends BaseRepository<PolicyDocument> {
    List<PolicyDocument> findByStatusOrderByEffectiveDateDesc(String status);
}
