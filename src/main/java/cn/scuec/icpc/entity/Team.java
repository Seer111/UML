package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_team")
public class Team extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String name;

    private Long captainId;

    @Column(length = 50)
    private String captainName;

    @Column(length = 100)
    private String targetContest;

    /** FORMING / ACTIVE / DISSOLVED */
    @Column(length = 20)
    private String status = "FORMING";

    private LocalDate formedDate;

    @Column(length = 1000)
    private String note;

    private Boolean published = false;

    private Integer memberCount = 0;

    @Column(precision = 6, scale = 2)
    private java.math.BigDecimal avgScore;
}
