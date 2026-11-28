package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.MembershipApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MembershipApplicationRepository extends BaseRepository<MembershipApplication> {
    long countByStatus(String status);
    List<MembershipApplication> findByStatusOrderByCreatedAtDesc(String status);
}
