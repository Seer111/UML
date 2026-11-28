package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_semester_registration", uniqueConstraints = @UniqueConstraint(
        name = "uk_registration_member_semester", columnNames = {"memberId", "semester"}))
public class SemesterRegistration extends BaseEntity {

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    @Column(nullable = false, length = 30)
    private String semester;

    private Boolean registered = false;

    private LocalDateTime registeredAt;

    @Column(precision = 6, scale = 2)
    private java.math.BigDecimal trainingCompletionRate;

    @Column(precision = 6, scale = 2)
    private java.math.BigDecimal attendanceRate;

    private Integer completedTasks = 0;

    private Integer totalTasks = 0;

    /** PASS / FAIL / PENDING */
    @Column(length = 20)
    private String assessmentStatus = "PENDING";

    private LocalDateTime assessedAt;

    @Column(length = 500)
    private String comment;
}
