package cn.scuec.icpc.entity;

import cn.scuec.icpc.common.BaseEntity;
import cn.scuec.icpc.security.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "sys_user", indexes = {
        @Index(name = "idx_user_username", columnList = "username", unique = true),
        @Index(name = "idx_user_member", columnList = "memberId")
})
public class UserAccount extends BaseEntity {

    @Column(nullable = false, length = 50, unique = true)
    private String username;

    @Column(nullable = false, length = 200)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String realName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role = Role.MEMBER;

    private Long memberId;

    @Column(length = 30)
    private String phone;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    private LocalDateTime lastLoginAt;
}
