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
@Table(name = "biz_asset")
public class Asset extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 50)
    private String category;

    private Integer quantity = 1;

    @Column(length = 20)
    private String unit = "件";

    /** IN_USE / IDLE / DAMAGED / DISPOSED / LOST */
    @Column(length = 20)
    private String status = "IN_USE";

    @Column(length = 50)
    private String keeper;

    @Column(length = 100)
    private String location;

    private LocalDate purchaseDate;

    @Column(precision = 12, scale = 2)
    private BigDecimal value;

    @Column(length = 500)
    private String note;
}
