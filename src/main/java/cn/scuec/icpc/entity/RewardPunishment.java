package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_reward_punishment")
public class RewardPunishment extends BaseEntity {

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    /** REWARD / PUNISHMENT */
    @Column(nullable = false, length = 20)
    private String type;

    @Column(length = 50)
    private String category;

    /** 优秀会员 / 优秀干事 / 警告 / 通报批评 / 暂停权限 / 取消资格 */
    @Column(length = 30)
    private String level;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 1000)
    private String reason;

    private LocalDate decisionDate;

    /** PENDING / APPROVED / PUBLISHED / REJECTED */
    @Column(length = 20)
    private String status = "PENDING";

    @Column(length = 50)
    private String approver;

    @Column(length = 500)
    private String note;
}
