package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.BusinessException;
import cn.scuec.icpc.common.PageResult;
import cn.scuec.icpc.security.Module;
import cn.scuec.icpc.security.PermissionLevel;
import cn.scuec.icpc.security.Permissions;
import cn.scuec.icpc.security.UserContext;
import cn.scuec.icpc.service.EntityRegistry;
import cn.scuec.icpc.service.GenericCrudService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crud/{entity}")
@RequiredArgsConstructor
public class GenericCrudController {

    private final GenericCrudService crudService;
    private final EntityRegistry registry;
    private final Permissions permissions;

    @GetMapping
    public ApiResponse<PageResult<?>> list(@PathVariable String entity,
                                           @RequestParam Map<String, String> params) {
        require(entity, PermissionLevel.READ);
        return ApiResponse.ok(crudService.list(entity, params));
    }

    @GetMapping("/{id}")
    public ApiResponse<?> get(@PathVariable String entity, @PathVariable Long id) {
        require(entity, PermissionLevel.READ);
        return ApiResponse.ok(crudService.get(entity, id));
    }

    @PostMapping
    public ApiResponse<?> create(@PathVariable String entity, @RequestBody Map<String, Object> body) {
        require(entity, PermissionLevel.WRITE);
        return ApiResponse.ok(crudService.create(entity, body));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable String entity, @PathVariable Long id,
                                 @RequestBody Map<String, Object> body) {
        require(entity, PermissionLevel.WRITE);
        return ApiResponse.ok(crudService.update(entity, id, body));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable String entity, @PathVariable Long id) {
        require(entity, PermissionLevel.WRITE);
        crudService.delete(entity, id);
        return ApiResponse.ok();
    }

    private void require(String entity, PermissionLevel level) {
        EntityRegistry.Meta meta = registry.get(entity);
        Module module = meta.getModule();
        if (!permissions.allow(UserContext.require().getRole(), module, level)) {
            throw new BusinessException(403, "当前角色无权" + (level == PermissionLevel.WRITE ? "修改" : "查看")
                    + module.getLabel() + "数据");
        }
    }
}
