package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_policy_document")
public class PolicyDocument extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    /** CHARTER / RULE / REGULATION */
    @Column(length = 30)
    private String category = "RULE";

    @Column(length = 30)
    private String version;

    private LocalDate effectiveDate;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String content;

    @Column(length = 300)
    private String fileUrl;

    /** DRAFT / PUBLICITY / EFFECTIVE / ARCHIVED */
    @Column(length = 20)
    private String status = "DRAFT";

    @Column(length = 500)
    private String changeNote;
}
