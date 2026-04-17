package com.hao.hao_blog_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.user.*;
import com.hao.hao_blog_backend.model.dto.vo.LoginUserVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
* @author haogu
* @description 针对表【user(用户)】的数据库操作Service
* @createDate 2026-03-27 16:02:08
*/
public interface UserService extends IService<User> {
    /**
     * 用户注册
     * @param userRegisterRequest
     * @return
     */
    Long regist(UserRegisterRequest userRegisterRequest);

    /**
     * 用户登录
     * @param userLoginRequest
     * @return
     */
    LoginUserVo login( HttpServletRequest request,UserLoginRequest userLoginRequest);

    /**
     * 管理员登录
     * @param request
     * @param userLoginRequest
     * @return
     */
    LoginUserVo adminLogin( HttpServletRequest request,UserLoginRequest userLoginRequest);
    /**
     * 获取登录信息
     * @param request
     * @return
     */
    LoginUserVo getLoginUser(HttpServletRequest request);

    /**
     * 退出
     * @param request
     * @return
     */
    Boolean logout(HttpServletRequest request);

    /**
     * 修改个人信息
     * @param request
     * @param userUpdateRequest
     * @return
     */
    LoginUserVo updateUser(HttpServletRequest request, UserUpdateRequest userUpdateRequest);

    /**
     * 上传头像
     * @param request
     * @param file
     * @return
     * @throws IOException
     */
    String UploadAvatar(HttpServletRequest request, MultipartFile file) throws IOException;

    /**
     * 筛选查询用户
     * @param userQueryRequest
     * @return
     */
    QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest);

    /**
     * 获取用户list
     * @param userList
     * @return
     */
    List<LoginUserVo> getUserVoList(List<User> userList);

    /**
     * 根据id获取用户
     * @param id
     * @return
     */
    LoginUserVo getUserVoById(Long id);

    Boolean deleteUserById(Long id);

    /**
     * 发送验证码
     * @param userPhoneRequest
     * @return
     */
    Boolean sendSMS(UserPhoneRequest userPhoneRequest);

    /**
     * 验证验证码是否有效
     * @param phone
     * @param code
     * @return
     */
    Boolean validSms(String phone,String code);
    /**
     * 首次登录写入密码
     */
    Boolean writePassword(HttpServletRequest request,UserRegisterRequest userRegisterRequest);

}
