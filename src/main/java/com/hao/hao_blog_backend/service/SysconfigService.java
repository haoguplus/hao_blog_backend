package com.hao.hao_blog_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.Sysconfig;
import com.hao.hao_blog_backend.model.dto.sysconfig.SysConfigUpdateRequest;
import com.hao.hao_blog_backend.model.dto.vo.SysConfigVo;
import com.hao.hao_blog_backend.model.dto.vo.SysInfo;
import jakarta.servlet.http.HttpServletRequest;

/**
* @author haogu
* @description 针对表【sysconfig(系统配置表)】的数据库操作Service
* @createDate 2026-03-31 03:03:44
*/
public interface SysconfigService extends IService<Sysconfig> {
    /**
     * 获取网站信息
     * @return
     */
    SysInfo getSysInfo();

    /**
     * 获取网站配置
     * @return
     */
    SysConfigVo getSysConfigVo();

    SysConfigVo setSysConfig(HttpServletRequest request,SysConfigUpdateRequest sysConfigUpdateRequest);

}
