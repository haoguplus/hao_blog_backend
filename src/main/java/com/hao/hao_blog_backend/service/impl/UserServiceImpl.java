package com.hao.hao_blog_backend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Validator;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.aliyun.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.BusinessException;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.manager.SmsManager;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.mapper.UserMapper;
import com.hao.hao_blog_backend.model.dto.user.*;
import com.hao.hao_blog_backend.model.dto.vo.LoginUserVo;
import com.hao.hao_blog_backend.service.BlogimagesService;
import com.hao.hao_blog_backend.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.TimeUnit;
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

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private SmsManager smsManager;

    /**
     * 注册 +手机号
     * @param userRegisterRequest
     * @return
     */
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

    /**
     * 登录+手机号
     * @param request
     * @param userLoginRequest
     * @return
     */
    @Override
    public LoginUserVo login(HttpServletRequest request, UserLoginRequest userLoginRequest) {
        String username = userLoginRequest.getUsername();
        Integer type = userLoginRequest.getType();
        String code = userLoginRequest.getCode();
        String password = userLoginRequest.getPassword();
        User user;
        ThrowUtils.ThrowIf(!ObjUtil.isNotNull(type),ErrorCode.PARAMS_ERROR,"登录类型不能为空");
        if(type == 1){
            /**
             * 密码登录
             * 可以通过用户名和密码进行登录
             */
            validUser(username, password);
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.and(wrapper ->
                    wrapper.eq("userAccount", username)
                            .or().eq("phone", username));
            queryWrapper.eq("userPassword", getEncryptPassword(password));
            user = this.baseMapper.selectOne(queryWrapper);
            ThrowUtils.ThrowIf(user == null,ErrorCode.OPERATION_ERROR,"账号或密码不正确");
        }else if(type == 0){
            /**
             * 验证码登录
             * 输入账号必须为手机号
             * 如果没用账号自动注册
             */
            boolean mobile = Validator.isMobile(username);
            ThrowUtils.ThrowIf(!mobile,ErrorCode.PARAMS_ERROR,"请输入正确手机号");
            ThrowUtils.ThrowIf(StrUtil.isBlank(code),ErrorCode.PARAMS_ERROR,"验证码不能为空");
            //判断验证码是否正确
            Boolean b = validSms(username, code);
            ThrowUtils.ThrowIf(!b,ErrorCode.PARAMS_ERROR,"验证码错误");
            //判断是否有当前用户
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", username);
            user = this.baseMapper.selectOne(queryWrapper);
            if(user == null){
                //没用用户 添加用户
                user = new User();
                user.setUserAccount(getRandUserName());
                user.setUserPassword("123456");
                user.setUserName("HAO"+RandomUtil.randomNumbers(5));
                user.setPhone(username);
                boolean isRegi = this.save(user);
                ThrowUtils.ThrowIf(!isRegi, ErrorCode.SYSTEM_ERROR,"注册失败，数据库错误");
                queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("phone", username);
                user = this.baseMapper.selectOne(queryWrapper);
            }
        }else{
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"登录类型错误");
        }
        request.getSession().setAttribute(UserConstan.USER_LOGIN_STATE, user);
        LoginUserVo loginUserVo = LoginUserVo.userToLoginUserVo(user);
        if(user.getUserPassword().equals("123456")){
            loginUserVo.setInit(true);
        }else{
            loginUserVo.setInit(false);
        }
        return loginUserVo;
    }

    /**
     * 管理登录 加手机号
     * @param request
     * @param userLoginRequest
     * @return
     */
    @Override
    public LoginUserVo adminLogin(HttpServletRequest request, UserLoginRequest userLoginRequest) {
        String username = userLoginRequest.getUsername();
        Integer type = userLoginRequest.getType();
        String code = userLoginRequest.getCode();
        String password = userLoginRequest.getPassword();
        User user;
        ThrowUtils.ThrowIf(!ObjUtil.isNotNull(type),ErrorCode.PARAMS_ERROR,"登录类型不能为空");
        if(type == 1){
            /**
             * 密码登录
             * 可以通过用户名和密码进行登录
             */
            validUser(username, password);
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.and(wrapper ->
                    wrapper.eq("userAccount", username)
                            .or().eq("phone", username));
            queryWrapper.eq("userPassword", getEncryptPassword(password));
            queryWrapper.eq("userRole", UserConstan.ADMIN_ROLE);
            user = this.baseMapper.selectOne(queryWrapper);
            ThrowUtils.ThrowIf(user == null,ErrorCode.OPERATION_ERROR,"账号或密码不正确");
        }else if(type == 0){
            /**
             * 验证码登录
             * 输入账号必须为手机号
             * 如果没用账号自动注册
             */
            boolean mobile = Validator.isMobile(username);
            ThrowUtils.ThrowIf(!mobile,ErrorCode.PARAMS_ERROR,"请输入正确手机号");
            ThrowUtils.ThrowIf(StrUtil.isBlank(code),ErrorCode.PARAMS_ERROR,"验证码不能为空");
            //判断验证码是否正确
            Boolean b = validSms(username, code);
            ThrowUtils.ThrowIf(!b,ErrorCode.PARAMS_ERROR,"验证码错误");
            //判断是否有当前用户
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("phone", username);
            queryWrapper.eq("userRole", UserConstan.ADMIN_ROLE);
            user = this.baseMapper.selectOne(queryWrapper);
            ThrowUtils.ThrowIf(user == null,ErrorCode.OPERATION_ERROR,"当前账号不是管理员");
        }else{
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"登录类型错误");
        }
        request.getSession().setAttribute(UserConstan.USER_LOGIN_STATE, user);
        return LoginUserVo.userToLoginUserVo(user);
    }

    @Override
    public LoginUserVo getLoginUser(HttpServletRequest request) {
        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
        User user1 = this.getById(user.getId());
        ThrowUtils.ThrowIf(user1 == null,ErrorCode.NOT_L0GIN_ERROR);
        LoginUserVo loginUserVo = LoginUserVo.userToLoginUserVo(user1);
        if(user1.getUserPassword().equals("123456")){
            loginUserVo.setInit(true);
        }else{
            loginUserVo.setInit(false);
        }
        return loginUserVo;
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
        user = this.getById(user.getId());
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

    @Override
    public Boolean sendSMS(UserPhoneRequest userPhoneRequest){
        ThrowUtils.ThrowIf(userPhoneRequest == null || userPhoneRequest.getPhone() == null
                ,ErrorCode.PARAMS_ERROR);
        String phone = userPhoneRequest.getPhone();
        // 手机号验证
        boolean mobile = Validator.isMobile(phone);
        ThrowUtils.ThrowIf(!mobile,ErrorCode.PARAMS_ERROR,"请输入正确的手机号");
        //获取限制键值
        String keyMinute = UserConstan.ONE_MINUTES + phone;
        String keyHour = UserConstan.ONE_HOURS + phone;
        String keyDay = UserConstan.ONE_DAYS + phone;
        ValueOperations<String, String> storeValue = stringRedisTemplate.opsForValue();
        // 存储手机号次数
        String vMinute = storeValue.get(keyMinute);
        String vHour = storeValue.get(keyHour);
        String vDay = storeValue.get(keyDay);

        ThrowUtils.ThrowIf(
                (vMinute != null && Long.parseLong(vMinute) >= 2)
                        || (vHour != null && Long.parseLong(vHour) >= 10)
                        || (vDay != null && Long.parseLong(vDay) >= 30),
                ErrorCode.OPERATION_ERROR,
                "发送验证码频繁，请稍后再试！"
        );

        Long minuteCount =  storeValue.increment(keyMinute,1);
        Long hourCount =  storeValue.increment(keyHour,1);
        Long dayCount = storeValue.increment(keyDay,1);
        ThrowUtils.ThrowIf(minuteCount == null || hourCount == null || dayCount == null,ErrorCode.SYSTEM_ERROR);
        // 第一次设置过期时间（后续自增不会重置过期）
        if (minuteCount == 1) {
            stringRedisTemplate.expire(keyMinute, 1, TimeUnit.MINUTES);
        }
        if (hourCount == 1) {
            stringRedisTemplate.expire(keyHour, 1, TimeUnit.HOURS);
        }
        if (dayCount == 1) {
            stringRedisTemplate.expire(keyDay, 1, TimeUnit.DAYS);
        }
        //发送验证码
        SendSmsVerifyCodeResponse sendSmsVerifyCodeResponse;
        String verifyCode;
        try{
            sendSmsVerifyCodeResponse = smsManager.sendPhoneSms(phone);
            // 严格判空，防止空指针
            ThrowUtils.ThrowIf(sendSmsVerifyCodeResponse == null || sendSmsVerifyCodeResponse.getBody() == null,
                    ErrorCode.OPERATION_ERROR, "短信服务商响应异常");
            String code = sendSmsVerifyCodeResponse.getBody().getCode();
            ThrowUtils.ThrowIf(!code.equals("OK"),ErrorCode.OPERATION_ERROR,"发送验证码失败");
            verifyCode = sendSmsVerifyCodeResponse.getBody().getModel().getVerifyCode();
        }catch (Exception e){
            log.error("短信发送失败，手机号：{%s}".formatted(phone), e);
            //发送失败回滚
            if(Long.parseLong(Objects.requireNonNull(storeValue.get(keyMinute))) > 0)
                storeValue.decrement(keyMinute,1);
            if(Long.parseLong(Objects.requireNonNull(storeValue.get(keyHour))) > 0)
                storeValue.decrement(keyHour,1);
            if(Long.parseLong(Objects.requireNonNull(storeValue.get(keyDay))) > 0)
                storeValue.decrement(keyDay,1);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR,"短信服务异常，请稍后再试");
        }
        //存储验证码
        HashMap<String,String> map = new HashMap<>();
        map.put("verifyCode",verifyCode);
        map.put("sendTime", DateUtil.now());
        storeValue.set(UserConstan.SMSPROFIX+phone,JSONUtil.toJsonStr(map),5,TimeUnit.MINUTES);
        return true;
    }

    @Override
    public Boolean validSms(String phone,String code) {
        ThrowUtils.ThrowIf(phone == null || code == null,ErrorCode.PARAMS_ERROR,"手机号和验证码不能为空");
        ValueOperations<String, String> ops = stringRedisTemplate.opsForValue();
        String jsonStr = ops.get(UserConstan.SMSPROFIX + phone);
        if(StrUtil.isBlank(jsonStr))return false;
        //比较验证码是否一致 先进行转换
        Map<String,String> mymap = JSONUtil.toBean(jsonStr, Map.class);
        String verifyCode = mymap.get("verifyCode");
        if(verifyCode.equals(code)){
            //验证成功删掉验证码
            stringRedisTemplate.delete(UserConstan.SMSPROFIX + phone);
            return true;
        }
        return false;
    }

    /**
     * 首次登录写入密码
     * @param userRegisterRequest
     * @return
     */
    @Override
    public Boolean writePassword(HttpServletRequest request, UserRegisterRequest userRegisterRequest) {
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR);
        //再查一遍
        user = this.getById(user.getId());
        ThrowUtils.ThrowIf(user == null,ErrorCode.OPERATION_ERROR,"当前用户不存在");
        ThrowUtils.ThrowIf(!user.getUserPassword().equals("123456"),ErrorCode.OPERATION_ERROR,"密码已经初始化，不能重复写入");
        String password = userRegisterRequest.getPassword().trim();
        String checkPassword = userRegisterRequest.getCheckPassword().trim();
        ThrowUtils.ThrowIf(StrUtil.isBlank(password),ErrorCode.PARAMS_ERROR,"密码不能为空");
        ThrowUtils.ThrowIf(password.length() < 6,ErrorCode.PARAMS_ERROR,"密码不能小于6位数");
        ThrowUtils.ThrowIf(password.contains(" "),ErrorCode.PARAMS_ERROR,"密码中不能包含空格");
        ThrowUtils.ThrowIf(!password.equals(checkPassword),ErrorCode.PARAMS_ERROR,"密码不一致");
        user.setUserPassword(getEncryptPassword(password));
        return this.updateById(user);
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

    public String getRandUserName() {
        // 最多重试5次，防止极端情况下死循环
        for (int i = 0; i < 5; i++) {
            // 生成6-10位随机数字
            String userName = RandomUtil.randomNumbers(RandomUtil.randomInt(6, 11));
            // 查重
            boolean exists = baseMapper.exists(Wrappers.lambdaQuery(User.class)
                    .eq(User::getUserName, userName));
            if (!exists) {
                return userName;
            }
        }
        // 重试多次都失败，给一个保底唯一用户名
        return "user" + System.currentTimeMillis();
    }
}




