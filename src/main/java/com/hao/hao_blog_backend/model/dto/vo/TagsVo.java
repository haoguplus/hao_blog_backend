package com.hao.hao_blog_backend.model.dto.vo;

import lombok.Data;

@Data
public class TagsVo {
    private int id;
    private String name;

    public TagsVo(int id, String name) {
        this.id = id;
        this.name = name;
    }
}
