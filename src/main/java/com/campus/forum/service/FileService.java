package com.campus.forum.service;

import com.campus.forum.exception.BusinessException;
import com.campus.forum.exception.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

/**
 * 文件存储服务：保存上传的图片并返回可访问的 URL
 */
@Service
public class FileService {

    private static final Set<String> ALLOWED_EXT = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp", ".bmp");

    private final Path uploadRoot;

    public FileService(@Value("${app.upload.dir:uploads}") String uploadDir) {
        Path p = Paths.get(uploadDir);
        if (!p.isAbsolute()) {
            p = Paths.get(System.getProperty("user.dir")).resolve(uploadDir).normalize();
        }
        this.uploadRoot = p;
        try {
            Files.createDirectories(uploadRoot);
        } catch (IOException e) {
            throw new IllegalStateException("无法创建上传目录: " + uploadRoot, e);
        }
    }

    public String getUploadDir() {
        return uploadRoot.toAbsolutePath().toString();
    }

    public String storeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请选择要上传的图片");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "只能上传图片文件");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".")).toLowerCase();
        }
        if (!ALLOWED_EXT.contains(ext)) {
            ext = ".png";
        }
        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        Path target = uploadRoot.resolve(filename).normalize();
        if (!target.getParent().equals(uploadRoot)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "非法的文件路径");
        }
        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "图片上传失败");
        }
        return "/uploads/" + filename;
    }
}
