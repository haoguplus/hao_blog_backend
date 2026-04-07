package com.hao.hao_blog_backend.model.dto.vo;

import lombok.Data;

import java.util.List;

@Data
public class ArticleCategoriesAndTags {
    List<CategoriesVo> categories;
    List<TagsVo> tags;
}
