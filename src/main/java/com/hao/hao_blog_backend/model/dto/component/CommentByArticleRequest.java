package com.hao.hao_blog_backend.model.dto.component;

import com.hao.hao_blog_backend.Request.PageRequest;
import lombok.Data;

@Data
public class CommentByArticleRequest extends PageRequest {
    private Long articleId;
}
