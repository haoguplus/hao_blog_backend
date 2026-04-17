package com.hao.hao_blog_backend.controller;


import cn.hutool.core.stream.StreamUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;

import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.user.*;
import com.hao.hao_blog_backend.model.dto.vo.LoginUserVo;

import com.hao.hao_blog_backend.response.BaseResponse;
import com.hao.hao_blog_backend.response.ResultUtils;
import com.hao.hao_blog_backend.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private UserService userService;

//    /**
//     * 注册
//     * @param userRegisterRequest
//     * @return
//     */
//    @PostMapping("/regist")
//    public BaseResponse<Long> regist(@RequestBody UserRegisterRequest userRegisterRequest) {
//        ThrowUtils.ThrowIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
//        Long regist = userService.regist(userRegisterRequest);
//        return ResultUtils.success(regist);
//    }

    /**
     * 登录
     * @param request
     * @param userLoginRequest
     * @return
     */
    @PostMapping("login")
    public BaseResponse<LoginUserVo> login(HttpServletRequest request,@RequestBody UserLoginRequest userLoginRequest) {
        ThrowUtils.ThrowIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        LoginUserVo login = userService.login(request,userLoginRequest);
        return ResultUtils.success(login);
    }

    @PostMapping("writePassword")
    public BaseResponse<Boolean> writePassword(HttpServletRequest request,@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.ThrowIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = userService.writePassword(request, userRegisterRequest);
        return ResultUtils.success(b);
    }

    /**
     * 管理员登录接口
     * @param request
     * @param userLoginRequest
     * @return
     */
    @PostMapping("adminLogin")
    public BaseResponse<LoginUserVo> adminLogin(HttpServletRequest request,@RequestBody UserLoginRequest userLoginRequest) {
        ThrowUtils.ThrowIf(userLoginRequest == null, ErrorCode.PARAMS_ERROR);
        LoginUserVo login = userService.adminLogin(request,userLoginRequest);
        return ResultUtils.success(login);
    }



    /**
     * 获取登录用户信息
     * @param request
     * @return
     */
    @GetMapping("/getLoginUser")
    public BaseResponse<LoginUserVo> getLoginUser(HttpServletRequest request){
        LoginUserVo loginUser = userService.getLoginUser(request);
        return ResultUtils.success(loginUser);
    }

    /**
     * 退出
     * @param request
     * @return
     */
    @PostMapping("/logout")
    public BaseResponse<Boolean> logout(HttpServletRequest request){
        Boolean logout = userService.logout(request);
        return ResultUtils.success(logout);
    }

    /**
     * 更新用户信息
     * @param request
     * @param userUpdateRequest
     * @return
     */
    @PostMapping("/updateUser")
    public BaseResponse<LoginUserVo> updateUser(HttpServletRequest request,@RequestBody UserUpdateRequest userUpdateRequest) {
        ThrowUtils.ThrowIf(userUpdateRequest == null, ErrorCode.PARAMS_ERROR);
        LoginUserVo loginUserVo = userService.updateUser(request, userUpdateRequest);
        return ResultUtils.success(loginUserVo);
    }

    /**
     * 上传头像
     * @param request
     * @param file
     * @return
     * @throws IOException
     */
    @PostMapping("/uploadAvatar")
    public BaseResponse<String> uploadAvatar(HttpServletRequest request,@RequestPart("file") MultipartFile file) throws IOException {
        ThrowUtils.ThrowIf(file == null, ErrorCode.PARAMS_ERROR);
        String link = userService.UploadAvatar(request, file);
        return ResultUtils.success(link);
    }

    /**
     * 发送验证码
     * @param userPhoneRequest
     * @return
     */
    @PostMapping("/sendSms")
    public BaseResponse<Boolean> sendSms(@RequestBody UserPhoneRequest userPhoneRequest){
        Boolean b = userService.sendSMS(userPhoneRequest);
        return ResultUtils.success(b);
    }

//    /**
//     * 验证测试接口
//     * @param phone
//     * @param code
//     * @return
//     */
//    @PostMapping("/validSms")
//    public BaseResponse<Boolean> validSms(String phone,String code){
//        Boolean b = userService.validSms(phone,code);
//        return ResultUtils.success(b);
//    }

    /**
     * 添加用户
     * @param userRegisterRequest
     * @return
     */
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    @PostMapping("/add")
    public BaseResponse<Long> addUser(@RequestBody UserRegisterRequest userRegisterRequest) {
        ThrowUtils.ThrowIf(userRegisterRequest == null, ErrorCode.PARAMS_ERROR);
        Long regist = userService.regist(userRegisterRequest);
        return ResultUtils.success(regist);
    }

    /**
     * 编辑用户
     * @param request
     * @param userUpdateRequest
     * @return
     */
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    @PostMapping("/editUser")
    public BaseResponse<LoginUserVo> editUser(HttpServletRequest request,@RequestBody UserUpdateRequest userUpdateRequest) {
        ThrowUtils.ThrowIf(userUpdateRequest == null, ErrorCode.PARAMS_ERROR);
        LoginUserVo loginUserVo = userService.updateUser(request, userUpdateRequest);
        return ResultUtils.success(loginUserVo);
    }

    /**
     * 分页查询用户
     * @param userQueryRequest
     * @return
     */
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    @PostMapping("/getUserListByPage")
    public BaseResponse<Page<LoginUserVo>> getUserListByPage(@RequestBody UserQueryRequest userQueryRequest){
        ThrowUtils.ThrowIf(userQueryRequest == null, ErrorCode.PARAMS_ERROR);
        long current = userQueryRequest.getCurrent();
        long pageSize = userQueryRequest.getPageSize();
        QueryWrapper<User> queryWrapper = userService.getQueryWrapper(userQueryRequest);
        Page<User> page = userService.page(new Page<>(current, pageSize), queryWrapper);
        Page<LoginUserVo> userVoPage = new Page<>(current, pageSize, page.getTotal());
        List<LoginUserVo> userVoList = userService.getUserVoList(page.getRecords());
        userVoPage.setRecords(userVoList);
        return ResultUtils.success(userVoPage);
    }

    /**
     * 根据id获取用户
     * @param id
     * @return
     */
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    @GetMapping("/getUserVoById")
    public BaseResponse<LoginUserVo> getUserVoById(Long id){
        ThrowUtils.ThrowIf(id == null, ErrorCode.PARAMS_ERROR);
        LoginUserVo userVoById = userService.getUserVoById(id);
        return ResultUtils.success(userVoById);
    }

    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    @PostMapping("/deleteUserById")
    public BaseResponse<Boolean> deleteUserVoById(Long id){
        ThrowUtils.ThrowIf(id == null, ErrorCode.PARAMS_ERROR);
        Boolean b = userService.deleteUserById(id);
        return ResultUtils.success(b);
    }



}
