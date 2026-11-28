package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_ability_assessment")
public class AbilityAssessment extends BaseEntity {

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    private LocalDate assessDate;

    /** 多边形能力：算法 / 数据结构 / 代码能力 / 思维速度 / 协作默契，1-10 分 */
    private Integer algorithm = 5;
    private Integer dataStructure = 5;
    private Integer coding = 5;
    private Integer thinking = 5;
    private Integer collaboration = 5;

    @Column(precision = 5, scale = 2)
    private java.math.BigDecimal totalScore;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String report;

    @Column(length = 50)
    private String assessor;
}
