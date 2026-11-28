package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "biz_activity_signup", uniqueConstraints = @UniqueConstraint(
        name = "uk_activity_member", columnNames = {"activityId", "memberId"}))
public class ActivitySignup extends BaseEntity {

    private Long activityId;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    private Boolean signedIn = false;

    private LocalDateTime signInTime;

    @Column(length = 300)
    private String note;
}
