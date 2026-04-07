package com.hao.hao_blog_backend.model.dto.user;

import lombok.Data;

import java.util.Date;
@Data
public class UserUpdateRequest {
    private Long id;


    /**
     * 用户昵称
     */
    private String userName;


    /**
     * 用户简介
     */
    private String userProfile;

}
