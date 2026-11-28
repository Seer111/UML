package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.security.Module;
import cn.scuec.icpc.security.Permissions;
import cn.scuec.icpc.security.SessionUser;
import cn.scuec.icpc.security.UserContext;
import cn.scuec.icpc.service.EntityRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cn.scuec.icpc.common.BaseEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meta")
@RequiredArgsConstructor
public class MetaController {

    private final EntityRegistry registry;
    private final Permissions permissions;

    @GetMapping("/entities")
    public ApiResponse<List<Map<String, Object>>> entities() {
        SessionUser user = UserContext.require();
        List<Map<String, Object>> list = registry.all().stream().map(m -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("key", m.getKey());
            row.put("label", m.getLabel());
            row.put("module", m.getModule().name());
            row.put("moduleLabel", m.getModule().getLabel());
            row.put("readOnly", m.isReadOnly());
            row.put("canRead", permissions.allow(user.getRole(), m.getModule(),
                    cn.scuec.icpc.security.PermissionLevel.READ));
            return row;
        }).toList();
        return ApiResponse.ok(list);
    }

    @GetMapping("/schema/{entity}")
    public ApiResponse<Map<String, Object>> schema(@PathVariable String entity) {
        EntityRegistry.Meta meta = registry.get(entity);
        List<Map<String, Object>> fields = new ArrayList<>();
        List<Class<?>> hierarchy = new ArrayList<>();
        Class<?> c = meta.getType();
        while (c != null && c != Object.class) {
            hierarchy.add(c);
            c = c.getSuperclass();
        }
        Collections.reverse(hierarchy);
        for (Class<?> clazz : hierarchy) {
            for (Field f : clazz.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || f.isSynthetic()) continue;
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("name", f.getName());
                row.put("type", f.getType().getSimpleName());
                row.put("audit", clazz.equals(BaseEntity.class));
                fields.add(row);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("key", meta.getKey());
        out.put("label", meta.getLabel());
        out.put("module", meta.getModule().name());
        out.put("readOnly", meta.isReadOnly());
        out.put("searchFields", List.of(meta.getSearchFields()));
        out.put("fields", fields);
        return ApiResponse.ok(out);
    }

    @GetMapping("/permissions")
    public ApiResponse<Map<String, String>> permissions() {
        SessionUser user = UserContext.require();
        Map<String, String> result = new LinkedHashMap<>();
        for (Module module : Module.values()) {
            var level = permissions.level(user.getRole(), module);
            if (level != cn.scuec.icpc.security.PermissionLevel.NONE) {
                result.put(module.name(), level.name());
            }
        }
        return ApiResponse.ok(result);
    }
}
