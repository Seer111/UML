package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ContestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContestResultRepository extends BaseRepository<ContestResult> {
    List<ContestResult> findByContestIdOrderByRankNoAsc(Long contestId);
    List<ContestResult> findByMemberId(Long memberId);
}
