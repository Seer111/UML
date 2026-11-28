package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_announcement", indexes = @Index(name = "idx_ann_status", columnList = "status"))
public class Announcement extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    /** RECRUIT / TRAINING / CONTEST / PUBLICITY / FINANCE / ELECTION / SYSTEM */
    @Column(length = 30)
    private String category = "SYSTEM";

    /** ALL / ROLE / DEPARTMENT / TEAM / MEMBER */
    @Column(length = 20)
    private String scope = "ALL";

    @Column(length = 100)
    private String scopeValue;

    private Boolean pinned = false;

    private LocalDateTime publishAt;

    /** DRAFT / SCHEDULED / PUBLISHED / ARCHIVED */
    @Column(length = 20)
    private String status = "DRAFT";

    @Column(length = 50)
    private String publisher;

    private Integer readCount = 0;

    @Column(length = 300)
    private String summary;
}
