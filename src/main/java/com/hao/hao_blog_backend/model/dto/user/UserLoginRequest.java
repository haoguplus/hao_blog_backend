package com.hao.hao_blog_backend.model.dto.user;

import lombok.Data;

import java.io.Serializable;

@Data
public class UserLoginRequest implements Serializable {
    private static long serialVersionUID = 1L;
    private String username;
    private String password;
}
