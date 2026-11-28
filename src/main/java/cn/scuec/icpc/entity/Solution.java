package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_solution")
public class Solution extends BaseEntity {

    private Long problemId;

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    private Long authorId;

    @Column(length = 50)
    private String authorName;

    /** DRAFT / PENDING / PUBLISHED / REJECTED */
    @Column(length = 20)
    private String status = "DRAFT";

    @Column(length = 500)
    private String reviewNote;
}
