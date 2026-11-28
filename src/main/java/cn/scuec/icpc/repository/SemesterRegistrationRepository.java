package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.SemesterRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface SemesterRegistrationRepository extends BaseRepository<SemesterRegistration> {
    List<SemesterRegistration> findBySemester(String semester);
    Optional<SemesterRegistration> findByMemberIdAndSemester(Long memberId, String semester);
    long countBySemesterAndAssessmentStatus(String semester, String assessmentStatus);
}
