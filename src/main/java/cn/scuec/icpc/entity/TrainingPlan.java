package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_training_plan")
public class TrainingPlan extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String title;

    /** 2026-FALL / 2027-SPRING / 2026-WINTER / 2027-SUMMER */
    @Column(length = 30)
    private String term;

    /** BASIC / STRENGTHEN / SPRINT */
    @Column(length = 20)
    private String phase = "BASIC";

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer weeklyFrequency;

    private Integer dailyHours;

    @Column(length = 500)
    private String modules;

    @Column(length = 1000)
    private String goal;

    /** DRAFT / PENDING / ACTIVE / CLOSED */
    @Column(length = 20)
    private String status = "DRAFT";

    private Long departmentId;
}
