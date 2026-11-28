package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_activity")
public class Activity extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 50)
    private String type;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    @Column(length = 150)
    private String location;

    @Column(length = 80)
    private String organizer;

    @Column(precision = 12, scale = 2)
    private BigDecimal budget;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String planContent;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String safetyPlan;

    /** DRAFT / PENDING / APPROVED / ONGOING / FINISHED / CANCELLED */
    @Column(length = 20)
    private String status = "DRAFT";

    @Column(length = 500)
    private String approvalNote;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String summary;

    private LocalDate summaryDate;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String feedback;

    private Integer signupCount = 0;
}
