package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.*;
import cn.scuec.icpc.entity.*;
import cn.scuec.icpc.repository.*;
import cn.scuec.icpc.security.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/system")
@RequiredArgsConstructor
public class SystemController {

    private final UserAccountRepository userRepo;
    private final OperationLogRepository logRepo;
    private final DictItemRepository dictRepo;
    private final BackupRecordRepository backupRepo;
    private final SystemConfigRepository configRepo;
    private final PasswordEncoder passwordEncoder;
    private final MemberRepository memberRepo;

    @GetMapping("/users")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.READ)
    public ApiResponse<PageResult<Map<String, Object>>> users(@RequestParam(defaultValue = "1") int page,
                                                             @RequestParam(defaultValue = "10") int size,
                                                             @RequestParam(required = false) String keyword,
                                                             @RequestParam(required = false) String role) {
        List<UserAccount> all = userRepo.findAll(Sort.by(Sort.Direction.DESC, "id"));
        List<UserAccount> filtered = all.stream()
                .filter(u -> keyword == null || keyword.isBlank()
                        || (u.getUsername() != null && u.getUsername().contains(keyword))
                        || (u.getRealName() != null && u.getRealName().contains(keyword)))
                .filter(u -> role == null || role.isBlank() || (u.getRole() != null && u.getRole().name().equals(role)))
                .toList();
        int from = Math.max(0, (page - 1) * size);
        int to = Math.min(filtered.size(), from + size);
        List<Map<String, Object>> items = new ArrayList<>();
        for (UserAccount u : from >= filtered.size() ? List.<UserAccount>of() : filtered.subList(from, to)) {
            items.add(view(u));
        }
        return ApiResponse.ok(new PageResult<>(items, filtered.size(), page, size));
    }

    @PostMapping("/users")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> createUser(@RequestBody Map<String, Object> body) {
        String username = Params.str(body, "username");
        if (username == null || username.isBlank()) throw new BusinessException("账号不能为空");
        if (userRepo.existsByUsername(username)) throw new BusinessException("账号已存在");
        UserAccount u = new UserAccount();
        u.setUsername(username);
        String pwd = Params.str(body, "password", "123456");
        u.setPasswordHash(passwordEncoder.encode(pwd));
        u.setRealName(Params.str(body, "realName", username));
        u.setRole(parseRole(Params.str(body, "role", "MEMBER")));
        u.setMemberId(Params.lng(body, "memberId"));
        u.setPhone(Params.str(body, "phone"));
        u.setStatus("ACTIVE");
        userRepo.save(u);
        return ApiResponse.ok(view(u));
    }

    @PutMapping("/users/{id}")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> updateUser(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        UserAccount u = userRepo.findById(id).orElseThrow(() -> new BusinessException("账号不存在"));
        if (body.containsKey("realName")) u.setRealName(Params.str(body, "realName"));
        if (body.containsKey("role")) u.setRole(parseRole(Params.str(body, "role")));
        if (body.containsKey("memberId")) u.setMemberId(Params.lng(body, "memberId"));
        if (body.containsKey("phone")) u.setPhone(Params.str(body, "phone"));
        if (body.containsKey("status")) u.setStatus(Params.str(body, "status"));
        userRepo.save(u);
        return ApiResponse.ok(view(u));
    }

    @PostMapping("/users/{id}/reset-password")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<Void> reset(@PathVariable Long id, @RequestBody(required = false) Map<String, Object> body) {
        UserAccount u = userRepo.findById(id).orElseThrow(() -> new BusinessException("账号不存在"));
        String pwd = body == null ? "123456" : Params.str(body, "password", "123456");
        if (pwd.length() < 6) throw new BusinessException("密码长度至少 6 位");
        u.setPasswordHash(passwordEncoder.encode(pwd));
        userRepo.save(u);
        return ApiResponse.ok(null);
    }

    @PostMapping("/users/{id}/toggle")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<Map<String, Object>> toggle(@PathVariable Long id) {
        UserAccount u = userRepo.findById(id).orElseThrow(() -> new BusinessException("账号不存在"));
        u.setStatus("ACTIVE".equals(u.getStatus()) ? "DISABLED" : "ACTIVE");
        userRepo.save(u);
        return ApiResponse.ok(view(u));
    }

    @GetMapping("/logs")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.READ)
    public ApiResponse<PageResult<OperationLog>> logs(@RequestParam(defaultValue = "1") int page,
                                                      @RequestParam(defaultValue = "15") int size) {
        var result = logRepo.findAll(PageRequest.of(Math.max(0, page - 1), size,
                Sort.by(Sort.Direction.DESC, "id")));
        return ApiResponse.ok(new PageResult<>(result.getContent(), result.getTotalElements(),
                page, size));
    }

    @GetMapping("/dicts")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.READ)
    public ApiResponse<List<DictItem>> dicts(@RequestParam(required = false) String type) {
        return ApiResponse.ok(type == null || type.isBlank() ? dictRepo.findAll() : dictRepo.findByTypeOrderBySortOrderAsc(type));
    }

    @PostMapping("/dicts")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<DictItem> createDict(@RequestBody Map<String, Object> body) {
        DictItem d = new DictItem();
        d.setType(Params.str(body, "type"));
        d.setLabel(Params.str(body, "label"));
        d.setValue(Params.str(body, "value"));
        d.setSortOrder(Params.intOr(body, "sortOrder", 0));
        d.setEnabled(Params.bool(body, "enabled"));
        d.setRemark(Params.str(body, "remark"));
        return ApiResponse.ok(dictRepo.save(d));
    }

    @DeleteMapping("/dicts/{id}")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<Void> deleteDict(@PathVariable Long id) {
        dictRepo.deleteById(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/configs")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.READ)
    public ApiResponse<List<SystemConfig>> configs() {
        return ApiResponse.ok(configRepo.findAll(Sort.by("configKey")));
    }

    @PutMapping("/configs/{key}")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<SystemConfig> updateConfig(@PathVariable String key, @RequestBody Map<String, Object> body) {
        SystemConfig cfg = configRepo.findByConfigKey(key).orElseGet(() -> {
            SystemConfig c = new SystemConfig();
            c.setConfigKey(key);
            return c;
        });
        cfg.setConfigValue(Params.str(body, "configValue"));
        if (body.containsKey("description")) cfg.setDescription(Params.str(body, "description"));
        if (body.containsKey("category")) cfg.setCategory(Params.str(body, "category"));
        return ApiResponse.ok(configRepo.save(cfg));
    }

    @GetMapping("/backups")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.READ)
    public ApiResponse<List<BackupRecord>> backups() {
        return ApiResponse.ok(backupRepo.findTop20ByOrderByCreatedAtDesc());
    }

    @PostMapping("/backup")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.WRITE)
    public ApiResponse<BackupRecord> backup() {
        String dir = System.getProperty("app.backup-dir", "./backups");
        String fileName = "icpc_lab_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".sql";
        try {
            Files.createDirectories(Paths.get(dir));
            Path target = Paths.get(dir, fileName).toAbsolutePath().normalize();
            String dump = findMysqldump();
            String port = System.getenv().getOrDefault("DB_PORT", "3306");
            String db = System.getenv().getOrDefault("DB_NAME", "icpc_lab");
            String user = System.getenv().getOrDefault("DB_USER", "root");
            List<String> cmd = new ArrayList<>(List.of(dump,
                    "--host=127.0.0.1", "--port=" + port, "--user=" + user,
                    "--default-character-set=utf8mb4", "--databases", db,
                    "--result-file=" + target));
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.environment().put("MYSQL_PWD", System.getenv().getOrDefault("DB_PASSWORD", ""));
            pb.redirectErrorStream(true);
            Process process = pb.start();
            String output = new String(process.getInputStream().readAllBytes());
            boolean finished = process.waitFor(120, java.util.concurrent.TimeUnit.SECONDS);
            if (!finished || process.exitValue() != 0 || !Files.exists(target)) {
                process.destroyForcibly();
                throw new BusinessException("备份失败：" + (output.isBlank() ? "mysqldump 执行异常" : output.trim()));
            }
            BackupRecord record = new BackupRecord();
            record.setFileName(fileName);
            record.setFilePath(target.toString());
            record.setSizeBytes(Files.size(target));
            record.setOperator(UserContext.get() == null ? "system" : UserContext.get().getRealName());
            record.setNote("手动备份");
            backupRepo.save(record);
            return ApiResponse.ok(record);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("备份失败：" + e.getMessage());
        }
    }

    @GetMapping("/info")
    @RequirePerm(module = "SYSTEM", level = PermissionLevel.READ)
    public ApiResponse<Map<String, Object>> info() {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("javaVersion", System.getProperty("java.version"));
        out.put("os", System.getProperty("os.name"));
        out.put("userCount", userRepo.count());
        out.put("memberCount", memberRepo.count());
        out.put("logCount", logRepo.count());
        out.put("serverTime", LocalDateTime.now().toString());
        out.put("dbUrl", "MySQL 8 / icpc_lab");
        return ApiResponse.ok(out);
    }

    private Map<String, Object> view(UserAccount u) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", u.getId());
        row.put("username", u.getUsername());
        row.put("realName", u.getRealName());
        row.put("role", u.getRole() == null ? null : u.getRole().name());
        row.put("roleLabel", u.getRole() == null ? "" : u.getRole().getLabel());
        row.put("memberId", u.getMemberId());
        row.put("phone", u.getPhone());
        row.put("status", u.getStatus());
        row.put("lastLoginAt", u.getLastLoginAt());
        row.put("createdAt", u.getCreatedAt());
        return row;
    }

    private Role parseRole(String name) {
        try {
            return Role.valueOf(name);
        } catch (Exception e) {
            throw new BusinessException("未知角色：" + name);
        }
    }

    private String findMysqldump() {
        List<String> candidates = new ArrayList<>(List.of("mysqldump",
                "C:\\Program Files\\MySQL\\MySQL Server 8.0\\bin\\mysqldump.exe",
                "C:\\Program Files\\MySQL\\MySQL Server 8.4\\bin\\mysqldump.exe"));
        for (String c : candidates) {
            if (c.contains("\\")) {
                if (new File(c).exists()) return c;
            } else {
                try {
                    Process p = new ProcessBuilder("cmd", "/c", "where", c).redirectErrorStream(true).start();
                    p.waitFor();
                    if (p.exitValue() == 0) return c;
                } catch (Exception ignored) {
                }
            }
        }
        throw new BusinessException("未找到 mysqldump，请确认 MySQL 客户端已安装并在 PATH 中");
    }
}
