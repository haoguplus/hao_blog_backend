package com.hao.hao_blog_backend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.BusinessException;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.mapper.UserMapper;
import com.hao.hao_blog_backend.model.dto.user.UserLoginRequest;
import com.hao.hao_blog_backend.model.dto.user.UserQueryRequest;
import com.hao.hao_blog_backend.model.dto.user.UserRegisterRequest;
import com.hao.hao_blog_backend.model.dto.user.UserUpdateRequest;
import com.hao.hao_blog_backend.model.dto.vo.LoginUserVo;
import com.hao.hao_blog_backend.service.BlogimagesService;
import com.hao.hao_blog_backend.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
* @author haogu
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2026-03-27 16:02:08
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService {

    // 读取配置文件中的路径
    @Value("${avatar.upload.path}")
    private String uploadPath;

    @Resource
    private BlogimagesService blogimagesService;

    @Override
    public Long regist( UserRegisterRequest userRegisterRequest) {
        String username = userRegisterRequest.getUsername();
        String password = userRegisterRequest.getPassword();
        String checkPassword = userRegisterRequest.getCheckPassword();
        validUser(username, password);
        ThrowUtils.ThrowIf(!password.equals(checkPassword),ErrorCode.PARAMS_ERROR,"密码不一致");
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", username);
        long count = this.baseMapper.selectCount(queryWrapper);
        ThrowUtils.ThrowIf(count>0, ErrorCode.OPERATION_ERROR,"用户已存在");
        QueryWrapper<User> queryWrapper1 = new QueryWrapper<>();
        count = this.baseMapper.selectCount(queryWrapper1);
        User user = new User();
        user.setUserAccount(username);
        user.setUserPassword(getEncryptPassword(password));
        user.setUserName("HAO"+(count+1));
        boolean b = this.save(user);
        ThrowUtils.ThrowIf(!b, ErrorCode.SYSTEM_ERROR,"注册失败，数据库错误");
        return user.getId();
    }

    @Override
    public LoginUserVo login(HttpServletRequest request, UserLoginRequest userLoginRequest) {
        String username = userLoginRequest.getUsername();
        String password = userLoginRequest.getPassword();
        validUser(username, password);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", username);
        queryWrapper.eq("userPassword", getEncryptPassword(password));
        User user = this.baseMapper.selectOne(queryWrapper);
        ThrowUtils.ThrowIf(user == null,ErrorCode.OPERATION_ERROR,"账号或密码不正确");
        request.getSession().setAttribute(UserConstan.USER_LOGIN_STATE, user);
        return LoginUserVo.userToLoginUserVo(user);
    }

    @Override
    public LoginUserVo adminLogin(HttpServletRequest request, UserLoginRequest userLoginRequest) {
        String username = userLoginRequest.getUsername();
        String password = userLoginRequest.getPassword();
        validUser(username, password);
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount", username);
        queryWrapper.eq("userPassword", getEncryptPassword(password));
        queryWrapper.eq("userRole", UserConstan.ADMIN_ROLE);
        User user = this.baseMapper.selectOne(queryWrapper);
        ThrowUtils.ThrowIf(user == null,ErrorCode.OPERATION_ERROR,"账号或密码不正确");
        request.getSession().setAttribute(UserConstan.USER_LOGIN_STATE, user);
        return LoginUserVo.userToLoginUserVo(user);
    }

    @Override
    public LoginUserVo getLoginUser(HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
        User user1 = this.getById(user.getId());
        ThrowUtils.ThrowIf(user1 == null,ErrorCode.NOT_L0GIN_ERROR);
        return LoginUserVo.userToLoginUserVo(user1);
    }

    @Override
    public Boolean logout(HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
        request.getSession().removeAttribute(UserConstan.USER_LOGIN_STATE);
        return true;
    }


    @Override
    public LoginUserVo updateUser(HttpServletRequest request, UserUpdateRequest userUpdateRequest) {
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
        ThrowUtils.ThrowIf(
                !Objects.equals(user.getId(), userUpdateRequest.getId()) &&
                        !Objects.equals(user.getUserRole(), UserConstan.ADMIN_ROLE)
                ,ErrorCode.NO_AUTH_ERROR);
        user.setUserName(userUpdateRequest.getUserName());
        user.setUserProfile(userUpdateRequest.getUserProfile());
        boolean b = this.updateById(user);
        ThrowUtils.ThrowIf(!b,ErrorCode.OPERATION_ERROR,"修改失败");
        //更新登录状态
        request.getSession().setAttribute(UserConstan.USER_LOGIN_STATE, user);
        return LoginUserVo.userToLoginUserVo(user);
    }

//    @Override
//    public String UploadAvatar(HttpServletRequest request, MultipartFile file) throws IOException {
//        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
//        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
//        validAvatar(file);
//        //获取文件信息
//        File dir = new File(uploadPath+"/"+user.getId());
//        if (!dir.exists()) dir.mkdirs();
//        String originalFilename = file.getOriginalFilename();
//        assert originalFilename != null;
//        String newFileName = new SimpleDateFormat("yyyyMMddHHmmssSSS").format(new Date());
//        String fileNameSuffix = originalFilename.substring(originalFilename.lastIndexOf("."));
//        String fileName = String.format("/%s%s",newFileName,fileNameSuffix);
//        //保存文件
//        file.transferTo(new File(dir+fileName));
//        //查出数据库原来的删掉
//        String orignAvatarName = user.getUserAvatar();
//        if(orignAvatarName!=null) {
//            File file1 = new File(dir + orignAvatarName);
//            if(file1.exists()) {
//                file1.delete();
//            }
//        }
//        //存进数据库
//        user.setUserAvatar(fileName);
//        this.baseMapper.updateById(user);
//        return fileName;
//    }
@Override
public String UploadAvatar(HttpServletRequest request, MultipartFile file) throws IOException {
    User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
    ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
    Blogimages blogimages = blogimagesService.putImages(request, file, 3, "logo");
    //存进数据库
    user.setUserAvatar(blogimages.getFilePath());
    this.baseMapper.updateById(user);
    return blogimages.getFilePath();
}

    @Override
    public QueryWrapper<User> getQueryWrapper(UserQueryRequest userQueryRequest) {
        ThrowUtils.ThrowIf(userQueryRequest == null,ErrorCode.PARAMS_ERROR,"参数为空");
        Long id = userQueryRequest.getId();
        String name = userQueryRequest.getUserName();
        String userAccount = userQueryRequest.getUserAccount();
        String userProfile = userQueryRequest.getUserProfile();
        String role = userQueryRequest.getUserRole();
        String sortField = userQueryRequest.getSortField();
        String sortOrder = userQueryRequest.getSortOrder();
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjUtil.isNotNull(id),"id",id);
        queryWrapper.eq(StrUtil.isNotBlank(role),"userRole",role);
        queryWrapper.like(StrUtil.isNotBlank(name),"userName",name);
        queryWrapper.like(StrUtil.isNotBlank(userAccount),"userAccount",userAccount);
        queryWrapper.like(StrUtil.isNotBlank(userProfile),"userProfile",userProfile);
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField),sortOrder.equals("ascend"),sortField);
        return queryWrapper;
    }

    @Override
    public List<LoginUserVo> getUserVoList(List<User> userList) {
        if(CollUtil.isEmpty(userList)) {
            return new ArrayList<>();
        }
        return userList.stream().map(LoginUserVo::userToLoginUserVo).collect(Collectors.toList());
    }

    @Override
    public LoginUserVo getUserVoById(Long id) {
        User user = this.getById(id);
        LoginUserVo loginUserVo = LoginUserVo.userToLoginUserVo(user);
        return loginUserVo;
    }

    @Override
    public Boolean deleteUserById(Long id) {
        User user = this.getById(id);
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_FOUND_ERROR,"没有这个用户");
        return this.removeById(id);
    }

    /**
     * 密码加密
     * @param password
     * @return
     */
    public String getEncryptPassword(String password) {
        final String SALT = "HAO_BLOG";
        return DigestUtil.md5Hex(password + SALT);
    }

    /**
     * 登录注册校验
     * @param username
     * @param password
     */
    public void validUser(String username, String password) {

        if(username==null||username.equals("")||password==null||password.equals("")){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号密码不能为空");
        }
        username = username.trim();
        password = password.trim();
        if(username.length()<6 || password.length()<6){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号密码不能小于6位");
        }
        if(username.contains(" ") || !username.matches("^[a-zA-Z0-9]+$")){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"账号不能包含空格");
        }
        if(password.contains(" ")){
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"密码不能包含空格");
        }
    }

    public void validAvatar(MultipartFile file) throws IOException {
        ThrowUtils.ThrowIf(file == null,ErrorCode.PARAMS_ERROR);
        String originalFilename = file.getOriginalFilename();
        String suffix = FileUtil.getSuffix(originalFilename);
        //检验文件大小
        final long ONE_M = 1024 * 1024L;
        long fileSize = file.getSize();
        ThrowUtils.ThrowIf(fileSize > ONE_M,ErrorCode.PARAMS_ERROR,"文件大小不能超过 2M");
        //允许上传的格式
        final List<String> list = Arrays.asList("jpeg", "jpg", "png", "webp");
        //检验图片格式
        ThrowUtils.ThrowIf(!list.contains(suffix),ErrorCode.PARAMS_ERROR,"图片格式错误");
    }
}




