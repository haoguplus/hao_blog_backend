package com.hao.hao_blog_backend.model.dto.file;

import io.swagger.v3.oas.models.security.SecurityScheme;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UploadPictureRequest {
    /**
     * 图片类型
     */
    Integer sourceType;
}
