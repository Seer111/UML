package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_training_checkin", uniqueConstraints = @UniqueConstraint(
        name = "uk_checkin_task_member", columnNames = {"taskId", "memberId"}))
public class TrainingCheckin extends BaseEntity {

    private Long taskId;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    /** DONE / PARTIAL / MISSING / LEAVE */
    @Column(length = 20)
    private String status = "DONE";

    private LocalDateTime completedAt;

    private Integer durationMinutes;

    private Integer problemsSolved = 0;

    @Column(length = 500)
    private String note;

    @Column(length = 300)
    private String leaveReason;
}
