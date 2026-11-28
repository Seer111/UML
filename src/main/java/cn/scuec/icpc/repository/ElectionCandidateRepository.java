package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ElectionCandidate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ElectionCandidateRepository extends BaseRepository<ElectionCandidate> {
    List<ElectionCandidate> findByElectionIdOrderByVotesDesc(Long electionId);
    long countByElectionId(Long electionId);
}
