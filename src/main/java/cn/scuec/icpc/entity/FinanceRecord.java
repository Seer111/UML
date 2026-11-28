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
@Table(name = "biz_finance_record", indexes = @Index(name = "idx_finance_date", columnList = "occurDate"))
public class FinanceRecord extends BaseEntity {

    /** INCOME / EXPENSE */
    @Column(nullable = false, length = 20)
    private String type;

    @Column(length = 50)
    private String category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate occurDate;

    @Column(length = 100)
    private String counterparty;

    @Column(length = 1000)
    private String description;

    @Column(length = 300)
    private String voucherUrl;

    /** true 表示单笔超过 500 元，需会长与指导老师共同审批 */
    private Boolean requiresDoubleApproval = false;

    private Boolean presidentApproved = false;

    private Boolean advisorApproved = false;

    private Boolean financeApproved = false;

    /** PENDING / APPROVED / REJECTED / PUBLICIZED */
    @Column(length = 20)
    private String approvalStatus = "PENDING";

    @Column(length = 50)
    private String approver;

    private LocalDate publicUntil;

    @Column(length = 30)
    private String semester;

    @Column(length = 500)
    private String note;
}
