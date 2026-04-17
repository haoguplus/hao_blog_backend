package com.hao.hao_blog_backend.model.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserLoginRequest implements Serializable {
    private static long serialVersionUID = 1L;
    private String username;
    private String password;
    private String code;
    /**
     * 0 验证码登录
     * 1 密码登录
     */
    private Integer type;
}
