package com.hao.hao_blog_backend.execption;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private int code;

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode) {
        this(errorCode.getCode(),errorCode.getMsg());
    }

    public BusinessException(ErrorCode errorCode, String message) {
        this(errorCode.getCode(),message);
    }
}
