package com.hao.hao_blog_backend.model.dto.vo;

import com.hao.hao_blog_backend.model.domain.User;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.Date;

/**
 * 用户登录vo
 */
@Data
public class LoginUserVo {
    /**
     * id
     */
    private Long id;

    /**
     * 账号
     */
    private String userAccount;


    /**
     * 用户昵称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 用户简介
     */
    private String userProfile;

    /**
     * 用户角色：user/VIP/admin
     */
    private String userRole;

    /**
     * 分享码
     */
    private String shareCode;
    /**
     * 手机号
     */
    private String phone;


    /**
     * 邀请用户 id
     */
    private Long inviteUser;

    /**
     * 是否首次登录
     */
    private boolean isInit;

    /**
     * 编辑时间
     */
    private Date editTime;

    /**
     * 创建时间
     */
    private Date createTime;


    public static LoginUserVo userToLoginUserVo(User user) {
        if (user == null) {
            return null;
        }
        LoginUserVo loginUserVo = new LoginUserVo();
        BeanUtils.copyProperties(user, loginUserVo);
        return loginUserVo;
    }

}