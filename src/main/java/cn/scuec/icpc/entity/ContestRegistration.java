package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_contest_registration", uniqueConstraints = @UniqueConstraint(
        name = "uk_contest_member", columnNames = {"contestId", "memberId"}))
public class ContestRegistration extends BaseEntity {

    private Long contestId;

    @Column(length = 150)
    private String contestName;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    private Long teamId;

    @Column(length = 50)
    private String teamName;

    @Column(length = 50)
    private String groupName;

    /** SUBMITTED / APPROVED / REJECTED / WAITLIST */
    @Column(length = 20)
    private String status = "SUBMITTED";

    private LocalDateTime registerTime;

    @Column(length = 50)
    private String reviewedBy;

    @Column(length = 500)
    private String note;

    @Column(precision = 10, scale = 2)
    private java.math.BigDecimal score;

    @Column(length = 50)
    private String award;
}
