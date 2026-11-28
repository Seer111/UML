package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_training_task", indexes = @Index(name = "idx_task_plan", columnList = "planId"))
public class TrainingTask extends BaseEntity {

    private Long planId;

    @Column(nullable = false, length = 150)
    private String title;

    /** DAILY / WEEKLY / SIMULATION / SPECIAL */
    @Column(length = 20)
    private String type = "WEEKLY";

    private Long problemSetId;

    /** ALL / OBSERVER / LAB / MEMBER / TEAM */
    @Column(length = 20)
    private String assigneeScope = "ALL";

    private Long scopeId;

    private LocalDateTime deadline;

    @Column(length = 1000)
    private String requirement;

    /** OPEN / CLOSED */
    @Column(length = 20)
    private String status = "OPEN";

    private LocalDateTime publishAt;
}
