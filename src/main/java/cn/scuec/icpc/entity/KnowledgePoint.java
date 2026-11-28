package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_knowledge_point")
public class KnowledgePoint extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String name;

    private Long parentId;

    private Integer level = 1;

    /** ENTRY / IMPROVE / ADVANCED / CONTEST */
    @Column(length = 20)
    private String difficulty = "ENTRY";

    @Column(length = 500)
    private String description;

    private Integer sortOrder = 0;
}
