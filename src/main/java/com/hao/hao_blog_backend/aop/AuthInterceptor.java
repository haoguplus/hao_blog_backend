package com.hao.hao_blog_backend.aop;

import cn.hutool.core.util.ObjUtil;
import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.BusinessException;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.vo.LoginUserVo;
import com.hao.hao_blog_backend.model.enums.UserRoleEnum;
import com.hao.hao_blog_backend.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuthInterceptor {
    @Resource
    private UserService userService;

    @Around("@annotation(authCheck)")
    public Object checkAuth(ProceedingJoinPoint joinPoint,AuthCheck authCheck) throws Throwable {
        //1.需要的权限
        String mustRole = authCheck.mustRole();
        //2.获取用户的权限
        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();
        LoginUserVo loginUser = userService.getLoginUser(request);
        //查看必须要的权限
        UserRoleEnum roleValue = UserRoleEnum.getRoleValue(mustRole);
        if (roleValue == null) {
            //没有必须执行的权限，放行
            return joinPoint.proceed();
        }

        //查看用户的权限
        UserRoleEnum roleValue1 = UserRoleEnum.getRoleValue(loginUser.getUserRole());
        if (roleValue1 == null) {
            // 找不到用户权限，没有权限
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }

        //都有权限值，比较是否一致
        if(!roleValue1.equals(UserRoleEnum.ADMIN) && !ObjUtil.equals(roleValue, roleValue1)){
            throw new BusinessException(ErrorCode.NO_AUTH_ERROR);
        }
        return joinPoint.proceed();


    }

}
