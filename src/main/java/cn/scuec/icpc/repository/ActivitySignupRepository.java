package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ActivitySignup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivitySignupRepository extends BaseRepository<ActivitySignup> {
    List<ActivitySignup> findByActivityId(Long activityId);
    boolean existsByActivityIdAndMemberId(Long activityId, Long memberId);
    long countByActivityIdAndSignedInTrue(Long activityId);
}
