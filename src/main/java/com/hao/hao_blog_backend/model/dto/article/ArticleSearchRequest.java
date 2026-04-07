package com.hao.hao_blog_backend.model.dto.article;

import com.hao.hao_blog_backend.Request.PageRequest;
import lombok.Data;

@Data
public class ArticleSearchRequest extends PageRequest {
    private String searchContent;
}
