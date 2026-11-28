package cn.scuec.icpc.common;

import cn.scuec.icpc.security.PermissionLevel;

import java.lang.annotation.*;

@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequirePerm {
    String module();
    PermissionLevel level() default PermissionLevel.READ;
}
