package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_problem", indexes = {
        @Index(name = "idx_problem_difficulty", columnList = "difficulty"),
        @Index(name = "idx_problem_kp", columnList = "knowledgePointId")
})
public class Problem extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    /** LUOGU / NOWCODER / CODEFORCES / HDU / CODING / LOCAL */
    @Column(length = 30)
    private String source = "LOCAL";

    @Column(length = 50)
    private String externalId;

    @Column(length = 300)
    private String link;

    /** ENTRY / IMPROVE / ADVANCED / ASIA_GOLD / ASIA_SILVER / ASIA_BRONZE */
    @Column(nullable = false, length = 20)
    private String difficulty = "ENTRY";

    private Long knowledgePointId;

    @Column(length = 300)
    private String tags;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String contentBrief;

    private Integer passCount = 0;

    private Integer submitCount = 0;
}
