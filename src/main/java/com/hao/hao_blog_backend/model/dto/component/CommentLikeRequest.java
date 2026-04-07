package com.hao.hao_blog_backend.model.dto.component;

import lombok.Data;

@Data
public class CommentLikeRequest {
    private Long commentId;
    private Long ArticleId;
}
