package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_position_appointment")
public class PositionAppointment extends BaseEntity {

    private Long memberId;

    /** PRESIDENT / VICE_PRESIDENT / MINISTER / DEPUTY_MINISTER / STAFF */
    @Column(nullable = false, length = 30)
    private String position;

    private Long departmentId;

    private LocalDate startDate;

    private LocalDate endDate;

    private Integer termNo = 1;

    @Column(length = 50)
    private String approvedBy;

    @Column(length = 500)
    private String note;
}
