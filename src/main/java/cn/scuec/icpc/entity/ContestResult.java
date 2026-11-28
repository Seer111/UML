package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "biz_contest_result")
public class ContestResult extends BaseEntity {

    private Long contestId;

    @Column(length = 150)
    private String contestName;

    private Long teamId;

    @Column(length = 50)
    private String teamName;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    private Integer rankNo;

    @Column(length = 50)
    private String award;

    @Column(precision = 10, scale = 2)
    private BigDecimal score;

    private Integer solvedCount;

    private Boolean isTeam = false;

    @Column(length = 500)
    private String note;
}
