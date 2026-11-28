package cn.scuec.icpc.controller;

import cn.scuec.icpc.common.ApiResponse;
import cn.scuec.icpc.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class UploadController {

    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp", "pdf",
            "doc", "docx", "xls", "xlsx", "ppt", "pptx", "zip", "mp4", "md", "txt");

    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    @PostMapping
    public ApiResponse<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                                   @RequestParam(defaultValue = "common") String category) {
        if (file == null || file.isEmpty()) throw new BusinessException("请选择要上传的文件");
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) throw new BusinessException("不支持的文件类型：" + ext);
        try {
            String safeCategory = category.replaceAll("[^a-zA-Z0-9_-]", "");
            Path dir = Paths.get(uploadDir, safeCategory).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String name = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            Path target = dir.resolve(name);
            file.transferTo(target.toFile());
            return ApiResponse.ok(Map.of("url", "/uploads/" + safeCategory + "/" + name, "name", original));
        } catch (Exception e) {
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
    }
}
