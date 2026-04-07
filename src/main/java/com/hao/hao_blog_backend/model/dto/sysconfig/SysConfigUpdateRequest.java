package com.hao.hao_blog_backend.model.dto.sysconfig;

import lombok.Data;

import java.io.Serializable;

@Data
public class SysConfigUpdateRequest implements Serializable {
    /**
     * 网站名字
     */
    private String siteName;
    /**
     * 标题
     */
    private String siteTitle;
    /**
     * 站长简介
     */
    private String siteIntroduction;
    /**
     * 站长名字
     */
    private String siteAuthor;

    /**
     * 网站关键字
     */
    private String siteKeywords;
    /**
     * 网站介绍
     */
    private String siteDescription;

    /**
     * 网站版权
     */
    private String siteCopyright;

    /**
     * 备案信息
     */
    private String siteIcp;

    /**
     * 评论开关
     */
    private String commentStatus;
}
