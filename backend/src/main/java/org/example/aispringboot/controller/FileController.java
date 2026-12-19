package org.example.aispringboot.controller;

import jakarta.annotation.Resource;
import org.example.aispringboot.common.Result;
import org.example.aispringboot.common.ResultCode;
import org.example.aispringboot.exception.BusinessException;
import org.example.aispringboot.service.AdminAuditService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 文件上传
 */
@PreAuthorize("hasAuthority('ROLE_2')")
@RestController
@RequestMapping("/api/file")
public class FileController {

    private static final List<String> ALLOWED_EXT = List.of("jpg", "jpeg", "png", "gif", "webp");

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;
    @Resource
    private AdminAuditService adminAuditService;

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String businessType,
            @RequestParam(required = false) String businessId,
            @RequestParam(required = false) String businessField) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "上传文件不能为空", null);
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEEDED.getCode(), "图片大小不能超过5MB", null);
        }
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex > -1) {
            ext = originalName.substring(dotIndex + 1).toLowerCase();
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException(ResultCode.PARAM_ERROR.getCode(), "只支持 jpg/jpeg/png/gif/webp 图片", null);
        }
        try {
            Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            String fileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
            file.transferTo(dir.resolve(fileName).toFile());
            Map<String, Object> data = new HashMap<>();
            String filePath = "/uploads/" + fileName;
            data.put("filePath", filePath);
            adminAuditService.record("UPLOAD_IMAGE", "FILE", filePath, originalName);
            return Result.ok(data);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED.getCode(), "文件上传失败", null);
        }
    }
}
