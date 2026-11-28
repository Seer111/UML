package cn.scuec.icpc.security;

import lombok.Getter;

@Getter
public enum Module {
    MEMBER("会员与组织"),
    ORG("组织架构"),
    ELECTION("换届选举"),
    DOCUMENT("章程制度"),
    REWARD("奖惩管理"),
    FINANCE("财务资产"),
    ASSET("资产台账"),
    ACTIVITY("活动管理"),
    KNOWLEDGE("知识点"),
    PROBLEM("题库"),
    TRAINING("训练管理"),
    CAMP("寒暑假集训"),
    CONTEST("赛事报名"),
    TEAM("组队管理"),
    NOTICE("通知公告"),
    REPORT("数据报表"),
    SYSTEM("系统管理"),
    SELF("个人中心");

    private final String label;

    Module(String label) { this.label = label; }
}
