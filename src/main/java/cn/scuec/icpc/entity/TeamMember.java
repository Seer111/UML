package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "biz_team_member", uniqueConstraints = @UniqueConstraint(
        name = "uk_team_member", columnNames = {"teamId", "memberId"}))
public class TeamMember extends BaseEntity {

    private Long teamId;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    @Column(length = 30)
    private String roleInTeam = "MEMBER";

    private LocalDate joinDate;

    private LocalDate leaveDate;
}
