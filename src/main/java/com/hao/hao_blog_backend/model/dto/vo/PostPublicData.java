package com.hao.hao_blog_backend.model.dto.vo;

import lombok.Data;

import java.util.HashMap;

@Data
public class PostPublicData {
    private HashMap<Integer,String> postType;
    private HashMap<Integer,String> mood;
    private HashMap<Integer,String> privacy;
}
