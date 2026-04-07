package com.hao.hao_blog_backend.model.dto.article;

import lombok.Data;

@Data
public class ArticleDetailPasswordRequest {
    private Long articleId;
    private String password;
}
