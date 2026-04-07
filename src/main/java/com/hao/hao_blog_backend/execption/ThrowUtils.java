package com.hao.hao_blog_backend.execption;

public class ThrowUtils {

    public static void ThrowIf(boolean condition, RuntimeException e){
        if(condition){
            throw e;
        }
    }

    public static void ThrowIf(boolean condition,ErrorCode errorCode){
       ThrowIf(condition,new BusinessException(errorCode));
    }

    public static void ThrowIf(boolean condition,ErrorCode errorCode,String message){
        ThrowIf(condition,new BusinessException(errorCode,message));
    }
}
