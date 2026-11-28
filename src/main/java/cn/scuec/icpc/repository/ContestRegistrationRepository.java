package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ContestRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContestRegistrationRepository extends BaseRepository<ContestRegistration> {
    List<ContestRegistration> findByContestId(Long contestId);
    List<ContestRegistration> findByMemberId(Long memberId);
    boolean existsByContestIdAndMemberId(Long contestId, Long memberId);
    long countByContestIdAndStatus(Long contestId, String status);
    long countByStatus(String status);
}
