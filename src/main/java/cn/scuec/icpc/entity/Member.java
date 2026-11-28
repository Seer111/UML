package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_member", indexes = {
        @Index(name = "idx_member_student_no", columnList = "studentNo", unique = true),
        @Index(name = "idx_member_type", columnList = "memberType"),
        @Index(name = "idx_member_status", columnList = "status")
})
public class Member extends BaseEntity {

    @Column(nullable = false, length = 30, unique = true)
    private String studentNo;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 10)
    private String gender;

    @Column(length = 20)
    private String grade;

    @Column(length = 80)
    private String major;

    @Column(length = 50)
    private String className;

    @Column(length = 30)
    private String phone;

    @Column(length = 100)
    private String email;

    /** OBSERVER / MEMBER / LAB_MEMBER */
    @Column(nullable = false, length = 30)
    private String memberType = "OBSERVER";

    private Long departmentId;

    /** PASS / FAIL / PENDING */
    @Column(length = 20)
    private String assessmentStatus = "PENDING";

    /** ACTIVE / OBSERVE_LIST / LEFT / REMOVED */
    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    private LocalDate joinDate;

    private LocalDate leaveDate;

    @Column(length = 500)
    private String skills;

    @Column(length = 1000)
    private String competitionExperience;

    @Column(length = 500)
    private String note;
}
