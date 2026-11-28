package cn.scuec.icpc.repository;

import cn.scuec.icpc.entity.ElectionVote;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ElectionVoteRepository extends BaseRepository<ElectionVote> {
    boolean existsByElectionIdAndVoterMemberId(Long electionId, Long voterMemberId);
    long countByElectionId(Long electionId);
    long countByCandidateId(Long candidateId);
}
