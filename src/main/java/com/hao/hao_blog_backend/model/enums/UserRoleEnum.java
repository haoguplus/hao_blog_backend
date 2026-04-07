package com.hao.hao_blog_backend.model.enums;

import cn.hutool.core.util.ObjUtil;

import lombok.Data;
import lombok.Getter;

@Getter
public enum UserRoleEnum {
    ADMIN("管理员","admin"),
    USER("普通用户","user"),
    VIP("VIP用户","vip");
    private String roleName;
    private String roleValue;
    private UserRoleEnum(String roleName, String roleValue) {
        this.roleName = roleName;
        this.roleValue = roleValue;
    }

    /**
     * 根据角色值获取角色
     * @param value
     * @return
     */
    public static UserRoleEnum getRoleValue(String value) {
        if(ObjUtil.isEmpty(value)){
            return null;
        }
        for(UserRoleEnum roleEnum : UserRoleEnum.values()) {
            if(ObjUtil.equals(roleEnum.getRoleValue(), value)) {
                return roleEnum;
            }
        }
        return null;
    }


}
