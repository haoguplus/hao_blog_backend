package com.hao.hao_blog_backend.response;

import com.hao.hao_blog_backend.execption.ErrorCode;
import lombok.Data;


@Data
public class BaseResponse<T>{
    private int code;
    private String msg;
    private T data;

    BaseResponse(int code, String msg, T data){
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    BaseResponse(int code, T data){
        this(code, "", data);
    }

    BaseResponse(ErrorCode errorCode){
        this(errorCode.getCode(), errorCode.getMsg(),null);
    }

}
