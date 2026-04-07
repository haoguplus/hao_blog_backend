package com.hao.hao_blog_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.constan.SiteConstan;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.BusinessException;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.mapper.SysconfigMapper;
import com.hao.hao_blog_backend.model.domain.Sysconfig;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.sysconfig.SysConfigUpdateRequest;
import com.hao.hao_blog_backend.model.dto.user.UserUpdateRequest;
import com.hao.hao_blog_backend.model.dto.vo.SysConfigVo;
import com.hao.hao_blog_backend.model.dto.vo.SysInfo;
import com.hao.hao_blog_backend.service.SysconfigService;

import com.hao.hao_blog_backend.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author haogu
* @description 针对表【sysconfig(系统配置表)】的数据库操作Service实现
* @createDate 2026-03-31 03:03:44
*/

@Service
public class SysconfigServiceImpl extends ServiceImpl<SysconfigMapper, Sysconfig>
    implements SysconfigService {

    @Resource
    UserService userService;

    @Override
    public SysInfo getSysInfo() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userRole",UserConstan.ADMIN_ROLE);
        User user = userService.getOne(queryWrapper);
        SysInfo sysInfo = new SysInfo();
        //查询网站站长
        sysInfo.setSiteLogo(user.getUserAvatar());
        sysInfo.setSiteIntroduction(user.getUserProfile());
        sysInfo.setSiteAuthor(user.getUserName());
        sysInfo.setSiteAuthorId(user.getId());
        //查询网站名字
        QueryWrapper<Sysconfig> queryWrapper1 = new QueryWrapper<>();
        List<Sysconfig> sysconfigs = this.baseMapper.selectList(queryWrapper1);
        for (Sysconfig sysconfig : sysconfigs) {
            switch(sysconfig.getConfigKey()){
                case "siteName":
                    sysInfo.setSiteName(sysconfig.getConfigValue());
                    break;
                case "siteTitle":
                    sysInfo.setSiteTitle(sysconfig.getConfigValue());
                    break;
                case "siteKeywords":
                    sysInfo.setSiteKeywords(sysconfig.getConfigValue());
                    break;
                case "siteDescription":
                    sysInfo.setSiteDescription(sysconfig.getConfigValue());
                    break;
                case "siteCopyright":
                    sysInfo.setSiteCopyright(sysconfig.getConfigValue());
                    break;
                case "siteIcp":
                    sysInfo.setSiteIcp(sysconfig.getConfigValue());
                    break;
                case "siteImgUrl":
                    sysInfo.setImageUrl(sysconfig.getConfigValue());
                    break;
                case "commentStatus":
                    sysInfo.setCommentStatus(sysconfig.getConfigValue());
            }
        }

        return sysInfo;
    }

    @Override
    public SysConfigVo getSysConfigVo() {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userRole",UserConstan.ADMIN_ROLE);
        User user = userService.getOne(queryWrapper);
        SysConfigVo sysInfo = new SysConfigVo();
        //查询网站站长
        sysInfo.setSiteLogo(user.getUserAvatar());
        sysInfo.setSiteIntroduction(user.getUserProfile());
        sysInfo.setSiteAuthor(user.getUserName());
        sysInfo.setSiteAuthorId(user.getId());
        //查询网站名字
        QueryWrapper<Sysconfig> queryWrapper1 = new QueryWrapper<>();
        List<Sysconfig> sysconfigs = this.baseMapper.selectList(queryWrapper1);
        for (Sysconfig sysconfig : sysconfigs) {
            switch(sysconfig.getConfigKey()){
                case "siteName":
                    sysInfo.setSiteName(sysconfig.getConfigValue());
                    break;
                case "siteTitle":
                    sysInfo.setSiteTitle(sysconfig.getConfigValue());
                    break;
                case "siteKeywords":
                    sysInfo.setSiteKeywords(sysconfig.getConfigValue());
                    break;
                case "siteDescription":
                    sysInfo.setSiteDescription(sysconfig.getConfigValue());
                    break;
                case "siteCopyright":
                    sysInfo.setSiteCopyright(sysconfig.getConfigValue());
                    break;
                case "siteIcp":
                    sysInfo.setSiteIcp(sysconfig.getConfigValue());
                    break;
                case "commentStatus":
                    sysInfo.setCommentStatus(sysconfig.getConfigValue());
                    break;
            }
        }

        return sysInfo;
    }

    @Override
    public SysConfigVo setSysConfig(HttpServletRequest request,SysConfigUpdateRequest sysConfigUpdateRequest) {
        try{
            String siteAuthor = sysConfigUpdateRequest.getSiteAuthor();
            String siteName = sysConfigUpdateRequest.getSiteName();
            String siteIntroduction = sysConfigUpdateRequest.getSiteIntroduction();
            String siteTitle = sysConfigUpdateRequest.getSiteTitle();
            String siteKeywords = sysConfigUpdateRequest.getSiteKeywords();
            String siteDescription = sysConfigUpdateRequest.getSiteDescription();
            String siteCopyright = sysConfigUpdateRequest.getSiteCopyright();
            String siteIcp = sysConfigUpdateRequest.getSiteIcp();
            //判断是否是数值选项
            int siteCommentStatus;
            try{
                siteCommentStatus = Integer.parseInt(sysConfigUpdateRequest.getCommentStatus());
                if(siteCommentStatus != 1 && siteCommentStatus != 0){
                    throw new BusinessException(ErrorCode.PARAMS_ERROR,"评论选项0和1，0关1开");
                }
            }catch (Exception e){
                throw new BusinessException(ErrorCode.PARAMS_ERROR,"是否开启评论需要传0或者1");
            }

            UserUpdateRequest userUpdateRequest = new UserUpdateRequest();
            //保存站长信息
            userUpdateRequest.setUserProfile(siteIntroduction);
            userUpdateRequest.setUserName(siteAuthor);
            userService.updateUser(request,userUpdateRequest);
            //保存网站信息
            updateConfig(SiteConstan.SITE_NAME,siteName);
            updateConfig(SiteConstan.SITE_TITLE,siteTitle);
            updateConfig(SiteConstan.SITE_KEYWORDS,siteKeywords);
            updateConfig(SiteConstan.SITE_DESCRIPTION,siteDescription);
            updateConfig(SiteConstan.SITE_COPYRIGHT,siteCopyright);
            updateConfig(SiteConstan.SITE_ICP,siteIcp);
            updateConfig(SiteConstan.SITE_COMMENT_STATUS,siteCommentStatus+"");
        }catch (BusinessException e){
            throw new BusinessException(ErrorCode.OPERATION_ERROR,e.getMessage());
        }catch (Exception e){
            throw new BusinessException(ErrorCode.OPERATION_ERROR,"修改失败");
        }
        //返回信息
        return getSysConfigVo();
    }

    /**
     * 修改系统配置
     * @param key  configKey 如 siteName
     * @param value  新的值
     */
    public void updateConfig(String key, String value) {
        LambdaUpdateWrapper<Sysconfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Sysconfig::getConfigKey, key)
                .set(Sysconfig::getConfigValue, value);
        this.update(wrapper);
    }


}




