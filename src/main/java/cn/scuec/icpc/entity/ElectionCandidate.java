package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_election_candidate")
public class ElectionCandidate extends BaseEntity {

    private Long electionId;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    @Column(nullable = false, length = 30)
    private String position;

    private Integer votes = 0;

    private Double voteRate = 0.0;

    /** PENDING / APPROVED / DISQUALIFIED / ELECTED / LOST */
    @Column(length = 20)
    private String status = "PENDING";

    @Column(length = 1000)
    private String statement;

    @Column(length = 500)
    private String reviewNote;
}
