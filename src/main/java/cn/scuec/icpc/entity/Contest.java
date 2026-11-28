package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_contest", indexes = @Index(name = "idx_contest_category", columnList = "category"))
public class Contest extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    /** SCHOOL / XCPC / NON_XCPC */
    @Column(nullable = false, length = 20)
    private String category;

    /** NETWORK / REGIONAL / NATIONAL / SCHOOL / PROVINCIAL */
    @Column(length = 20)
    private String stage;

    @Column(length = 50)
    private String level;

    private LocalDate contestDate;

    private LocalDate registrationDeadline;

    @Column(length = 150)
    private String location;

    @Column(length = 2000)
    private String rules;

    /** PLANNING / REGISTRATION / RUNNING / FINISHED / CANCELLED */
    @Column(length = 20)
    private String status = "PLANNING";

    @Column(length = 1000)
    private String description;

    private Integer quota;

    @Column(length = 80)
    private String organizer;

    @Column(precision = 10, scale = 2)
    private BigDecimal fee;

    private Integer registrationCount = 0;
}
