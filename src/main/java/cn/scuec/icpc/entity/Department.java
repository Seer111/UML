package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "biz_department")
public class Department extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 30)
    private String code;

    /** FUNCTIONAL / COMPETITION / ADMIN */
    @Column(length = 30)
    private String type = "FUNCTIONAL";

    @Column(length = 50)
    private String leaderName;

    @Column(length = 500)
    private String description;

    private Integer sortOrder = 0;
}
