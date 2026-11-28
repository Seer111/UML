package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_camp_schedule")
public class CampSchedule extends BaseEntity {

    private Long campId;

    @Column(nullable = false)
    private LocalDate scheduleDate;

    @Column(length = 300)
    private String morning;

    @Column(length = 300)
    private String afternoon;

    @Column(length = 300)
    private String evening;

    @Column(length = 300)
    private String note;
}
