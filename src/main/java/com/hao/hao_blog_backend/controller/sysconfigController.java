package com.hao.hao_blog_backend.controller;

import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.dto.sysconfig.SysConfigUpdateRequest;
import com.hao.hao_blog_backend.model.dto.vo.SysConfigVo;
import com.hao.hao_blog_backend.model.dto.vo.SysInfo;
import com.hao.hao_blog_backend.response.BaseResponse;
import com.hao.hao_blog_backend.response.ResultUtils;
import com.hao.hao_blog_backend.service.SysconfigService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;

@RestController
@RequestMapping("/sys")
public class sysconfigController {
    @Resource
    SysconfigService sysconfigService;
    @GetMapping("/getSysInfo")
    public BaseResponse<SysInfo> getSysInfo(){
        SysInfo sysInfo = sysconfigService.getSysInfo();
        return ResultUtils.success(sysInfo);
    }

    @GetMapping("/getSysConfig")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<SysConfigVo> getSysConfig(){
        SysConfigVo sysConfigVo = sysconfigService.getSysConfigVo();
        return ResultUtils.success(sysConfigVo);
    }

    @PostMapping("/setSysConfig")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<SysConfigVo> setSysConfig(HttpServletRequest request, @RequestBody SysConfigUpdateRequest sysConfigUpdateRequest){
        ThrowUtils.ThrowIf(sysConfigUpdateRequest==null, ErrorCode.PARAMS_ERROR);
        SysConfigVo sysConfigVo = sysconfigService.setSysConfig(request, sysConfigUpdateRequest);
        return ResultUtils.success(sysConfigVo);
    }

    @GetMapping("getAuthor")
    public BaseResponse<HashMap<String,String>> getAuthor(){
        HashMap<String, String> authorInfo = new HashMap<>();
        authorInfo.put("QQ","1091527204");
        authorInfo.put("Wechat","wx_hao_sy");
        authorInfo.put("GitHub","https://github.com/haoguplus?ref=jguli.cn");
        return ResultUtils.success(authorInfo);
    }
}
