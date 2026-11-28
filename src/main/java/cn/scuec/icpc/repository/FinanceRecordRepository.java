package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.FinanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.math.BigDecimal;

public interface FinanceRecordRepository extends BaseRepository<FinanceRecord> {
    long countByApprovalStatus(String approvalStatus);
    List<FinanceRecord> findByTypeOrderByOccurDateDesc(String type);
    @Query("select coalesce(sum(f.amount),0) from FinanceRecord f where f.type = :type and f.approvalStatus = 'APPROVED'")
    BigDecimal sumApprovedAmount(@Param("type") String type);
}
