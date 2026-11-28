package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_election")
public class Election extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String title;

    /** ELECTION / RECALL */
    @Column(nullable = false, length = 20)
    private String type = "ELECTION";

    private LocalDate startDate;

    private LocalDate endDate;

    /** PREPARING / PUBLICITY / VOTING / CLOSED */
    @Column(length = 20)
    private String status = "PREPARING";

    private Integer totalVoters = 0;

    private Integer actualVoters = 0;

    @Column(length = 2000)
    private String description;

    @Column(length = 1000)
    private String resultNote;
}
