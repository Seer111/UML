package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_election_vote", uniqueConstraints = @UniqueConstraint(
        name = "uk_vote_election_voter", columnNames = {"electionId", "voterMemberId"}))
public class ElectionVote extends BaseEntity {

    private Long electionId;

    private Long voterMemberId;

    private Long candidateId;

    @Column(length = 20)
    private String voteType = "ELECTION";
}
