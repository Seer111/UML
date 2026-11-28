package cn.scuec.icpc.security;

import lombok.Getter;

@Getter
public enum Role {
    ADMIN("系统管理员"),
    PRESIDENT("会长"),
    VICE_PRESIDENT("副会长"),
    MINISTER("部长"),
    DEPUTY_MINISTER("副部长"),
    STAFF("干事"),
    LAB_MEMBER("竞赛实验室成员"),
    MEMBER("正式会员"),
    OBSERVER("观察会员"),
    ADVISOR("指导老师");

    private final String label;

    Role(String label) { this.label = label; }

    public boolean isLeader() {
        return this == PRESIDENT || this == VICE_PRESIDENT;
    }

    public boolean isManager() {
        return this == ADMIN || isLeader() || this == MINISTER || this == DEPUTY_MINISTER;
    }
}
