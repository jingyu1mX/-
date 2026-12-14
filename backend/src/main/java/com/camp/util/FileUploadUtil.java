package com.camp.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传工具
 */
@Component
public class FileUploadUtil {

    @Value("${camp.upload.path}")
    private String uploadPath;

    /**
     * 上传文件，返回可访问的相对 URL
     */
    public String upload(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        String origin = file.getOriginalFilename();
        String suffix = "";
        if (origin != null && origin.contains(".")) {
            suffix = origin.substring(origin.lastIndexOf("."));
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
        File dir = new File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File dest = new File(dir, fileName);
        file.transferTo(dest);
        return "/uploads/" + fileName;
    }
}
