package cn.scuec.icpc.security;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

/**
 * 依据《需求分析说明书》2.4 角色权限矩阵落地的模块级权限。
 * 说明：△受限权限在服务层按“本人/本部门/所在队伍”进一步收敛，此处定义模块上限。
 */
@Component
public class Permissions {

    private final Map<Role, Map<Module, PermissionLevel>> matrix = new EnumMap<>(Role.class);

    @PostConstruct
    public void init() {
        for (Role role : Role.values()) {
            Map<Module, PermissionLevel> row = new EnumMap<>(Module.class);
            for (Module m : Module.values()) row.put(m, PermissionLevel.NONE);
            matrix.put(role, row);
        }

        grant(Role.ADMIN, PermissionLevel.WRITE, Module.values());

        grant(Role.PRESIDENT, PermissionLevel.WRITE, Module.MEMBER, Module.ORG, Module.ELECTION,
                Module.DOCUMENT, Module.REWARD, Module.FINANCE, Module.ASSET, Module.ACTIVITY,
                Module.TRAINING, Module.CAMP, Module.CONTEST, Module.TEAM, Module.NOTICE,
                Module.REPORT, Module.SELF);
        grant(Role.PRESIDENT, PermissionLevel.READ, Module.KNOWLEDGE, Module.PROBLEM);

        grant(Role.VICE_PRESIDENT, PermissionLevel.WRITE, Module.MEMBER, Module.ORG, Module.ELECTION,
                Module.DOCUMENT, Module.REWARD, Module.FINANCE, Module.ASSET, Module.ACTIVITY,
                Module.TRAINING, Module.CAMP, Module.CONTEST, Module.TEAM, Module.NOTICE,
                Module.REPORT, Module.SELF);
        grant(Role.VICE_PRESIDENT, PermissionLevel.READ, Module.KNOWLEDGE, Module.PROBLEM);

        grant(Role.MINISTER, PermissionLevel.WRITE, Module.ACTIVITY, Module.TRAINING, Module.CAMP,
                Module.NOTICE, Module.SELF);
        grant(Role.MINISTER, PermissionLevel.READ, Module.MEMBER, Module.ORG, Module.ELECTION,
                Module.DOCUMENT, Module.REWARD, Module.FINANCE, Module.ASSET, Module.KNOWLEDGE,
                Module.PROBLEM, Module.CONTEST, Module.TEAM, Module.REPORT);

        grant(Role.DEPUTY_MINISTER, PermissionLevel.WRITE, Module.ACTIVITY, Module.TRAINING, Module.CAMP,
                Module.NOTICE, Module.SELF);
        grant(Role.DEPUTY_MINISTER, PermissionLevel.READ, Module.MEMBER, Module.ORG, Module.ELECTION,
                Module.DOCUMENT, Module.REWARD, Module.FINANCE, Module.ASSET, Module.KNOWLEDGE,
                Module.PROBLEM, Module.CONTEST, Module.TEAM, Module.REPORT);

        grant(Role.STAFF, PermissionLevel.WRITE, Module.PROBLEM, Module.TRAINING, Module.NOTICE, Module.SELF);
        grant(Role.STAFF, PermissionLevel.READ, Module.MEMBER, Module.ORG, Module.ELECTION, Module.DOCUMENT,
                Module.ASSET, Module.ACTIVITY, Module.KNOWLEDGE, Module.CAMP, Module.CONTEST,
                Module.TEAM, Module.REPORT);

        grant(Role.LAB_MEMBER, PermissionLevel.READ, Module.MEMBER, Module.ORG, Module.DOCUMENT,
                Module.ACTIVITY, Module.KNOWLEDGE, Module.PROBLEM, Module.TRAINING, Module.CAMP,
                Module.CONTEST, Module.TEAM, Module.NOTICE, Module.REPORT, Module.SELF);

        grant(Role.MEMBER, PermissionLevel.READ, Module.MEMBER, Module.DOCUMENT, Module.ACTIVITY,
                Module.ELECTION, Module.KNOWLEDGE, Module.PROBLEM, Module.TRAINING, Module.CAMP, Module.CONTEST,
                Module.NOTICE, Module.SELF);

        grant(Role.OBSERVER, PermissionLevel.READ, Module.MEMBER, Module.DOCUMENT, Module.ACTIVITY,
                Module.KNOWLEDGE, Module.PROBLEM, Module.TRAINING, Module.CAMP, Module.CONTEST,
                Module.NOTICE, Module.SELF);

        grant(Role.ADVISOR, PermissionLevel.WRITE, Module.FINANCE, Module.CONTEST, Module.SELF);
        grant(Role.ADVISOR, PermissionLevel.READ, Module.MEMBER, Module.ORG, Module.ELECTION, Module.DOCUMENT,
                Module.REWARD, Module.ASSET, Module.ACTIVITY, Module.KNOWLEDGE, Module.PROBLEM,
                Module.TRAINING, Module.CAMP, Module.TEAM, Module.NOTICE, Module.REPORT);
    }

    private void grant(Role role, PermissionLevel level, Module... modules) {
        for (Module m : modules) matrix.get(role).put(m, level);
    }

    public PermissionLevel level(Role role, Module module) {
        if (role == null) return PermissionLevel.NONE;
        return matrix.getOrDefault(role, Map.of()).getOrDefault(module, PermissionLevel.NONE);
    }

    public boolean allow(Role role, Module module, PermissionLevel required) {
        PermissionLevel actual = level(role, module);
        return actual.ordinal() >= required.ordinal();
    }
}
