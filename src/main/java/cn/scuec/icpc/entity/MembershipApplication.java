package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_membership_application", indexes = @Index(name = "idx_app_status", columnList = "status"))
public class MembershipApplication extends BaseEntity {

    @Column(nullable = false, length = 50)
    private String applicantName;

    @Column(nullable = false, length = 30)
    private String studentNo;

    @Column(length = 10)
    private String gender;

    @Column(length = 20)
    private String grade;

    @Column(length = 80)
    private String major;

    @Column(length = 30)
    private String phone;

    @Column(length = 100)
    private String email;

    /** GENERAL / COMPETITION */
    @Column(nullable = false, length = 20)
    private String direction = "COMPETITION";

    @Column(length = 1000)
    private String experience;

    private Integer interviewScore;

    @Column(length = 500)
    private String interviewNote;

    /** SUBMITTED / REVIEWING / APPROVED / REJECTED */
    @Column(nullable = false, length = 20)
    private String status = "SUBMITTED";

    @Column(length = 50)
    private String reviewer;

    private LocalDateTime reviewedAt;

    @Column(length = 500)
    private String resultNote;

    private Long createdMemberId;
}
