package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_training_camp")
public class TrainingCamp extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    /** WINTER / SUMMER */
    @Column(nullable = false, length = 20)
    private String type;

    private Integer year;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(length = 150)
    private String location;

    @Column(length = 2000)
    private String schedule;

    /** PLANNING / ONGOING / FINISHED */
    @Column(length = 20)
    private String status = "PLANNING";

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String summary;

    private Integer memberCount = 0;
}
