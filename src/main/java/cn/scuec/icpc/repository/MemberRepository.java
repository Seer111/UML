package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

public interface MemberRepository extends BaseRepository<Member> {
    Optional<Member> findByStudentNo(String studentNo);
    boolean existsByStudentNo(String studentNo);
    long countByMemberType(String memberType);
    long countByStatus(String status);
    List<Member> findByStatus(String status);
    List<Member> findByDepartmentId(Long departmentId);
    List<Member> findByMemberType(String memberType);
}
