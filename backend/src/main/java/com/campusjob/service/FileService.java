package com.campusjob.service;

import com.campusjob.common.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class FileService {

    private static final List<String> ALLOW_SUFFIX = Arrays.asList("jpg", "jpeg", "png", "gif", "webp");

    @Value("${campus.upload.dir}")
    private String uploadDir;

    /**
     * F07 上传图片：保存到 upload/yyyyMMdd 目录，返回可直接访问的 URL
     */
    public String upload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }
        String original = file.getOriginalFilename();
        if (original == null || !original.contains(".")) {
            throw new BusinessException("图片文件名不合法");
        }
        String suffix = original.substring(original.lastIndexOf('.') + 1).toLowerCase();
        if (!ALLOW_SUFFIX.contains(suffix)) {
            throw new BusinessException("仅支持 jpg、jpeg、png、gif、webp 格式的图片");
        }

        String day = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        File dir = new File(uploadDir, day).getAbsoluteFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("上传目录创建失败，请检查配置");
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + "." + suffix;
        File target = new File(dir, fileName);
        try (var in = file.getInputStream()) {
            java.nio.file.Files.copy(in, target.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("图片保存失败", e);
            throw new BusinessException("图片保存失败，请稍后重试");
        }
        return "/upload/" + day + "/" + fileName;
    }
}