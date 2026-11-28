package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.CampMember;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CampMemberRepository extends BaseRepository<CampMember> {
    List<CampMember> findByCampId(Long campId);
    long countByCampId(Long campId);
}
