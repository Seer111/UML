package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_problem_set")
public class ProblemSet extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    /** KNOWLEDGE / DIFFICULTY / TOPIC / CONTEST */
    @Column(length = 30)
    private String type = "KNOWLEDGE";

    @Column(length = 1000)
    private String description;

    /** ALL / OBSERVER / LAB / MEMBER */
    @Column(length = 30)
    private String targetGroup = "ALL";

    @Column(length = 20)
    private String difficulty = "ENTRY";

    /** DRAFT / PUBLISHED / ARCHIVED */
    @Column(length = 20)
    private String status = "DRAFT";

    private Integer problemCount = 0;
}
