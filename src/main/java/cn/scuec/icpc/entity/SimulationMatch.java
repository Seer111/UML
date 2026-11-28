package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_simulation_match")
public class SimulationMatch extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String contestName;

    private LocalDate matchDate;

    private Long teamId;

    private String teamName;

    private Integer rankNo;

    private Integer solvedCount = 0;

    private Integer penalties = 0;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String analysis;

    @Column(length = 1000)
    private String ruleNotes;
}
