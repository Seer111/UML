package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "biz_camp_member", uniqueConstraints = @UniqueConstraint(
        name = "uk_camp_member", columnNames = {"campId", "memberId"}))
public class CampMember extends BaseEntity {

    private Long campId;

    private Long memberId;

    @Column(length = 50)
    private String memberName;

    private Long teamId;

    @Column(length = 50)
    private String teamName;

    @Column(precision = 6, scale = 2)
    private BigDecimal attendanceRate;

    @Column(precision = 6, scale = 2)
    private BigDecimal taskCompletion;

    @Column(length = 500)
    private String note;
}
