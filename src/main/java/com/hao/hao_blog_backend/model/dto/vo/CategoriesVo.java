package com.hao.hao_blog_backend.model.dto.vo;

import lombok.Data;

@Data
public class CategoriesVo {
    private int id;
    private String name;

    public CategoriesVo(int id,String name) {
        this.id = id;
        this.name = name;
    }
}
