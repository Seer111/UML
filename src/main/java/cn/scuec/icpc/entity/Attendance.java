package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_attendance", indexes = @Index(name = "idx_attendance_member", columnList = "memberId"))
public class Attendance extends BaseEntity {

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    /** TRAINING / ACTIVITY / CAMP / MEETING / SIMULATION */
    @Column(nullable = false, length = 30)
    private String eventType;

    private Long eventId;

    @Column(length = 150)
    private String eventName;

    @Column(nullable = false)
    private LocalDate attendDate;

    /** PRESENT / LATE / ABSENT / LEAVE */
    @Column(nullable = false, length = 20)
    private String status = "PRESENT";

    @Column(length = 300)
    private String note;
}
