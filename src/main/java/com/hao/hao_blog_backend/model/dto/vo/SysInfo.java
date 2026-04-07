package com.hao.hao_blog_backend.model.dto.vo;


import java.io.Serializable;
import lombok.Data;

@Data
public class SysInfo implements Serializable {

    /**
     * 网站名字
     */
    private String siteName;
    /**
     * 标题
     */
    private String siteTitle;
    /**
     * 站长logo
     */
    private String siteLogo;
    /**
     * 站长简介
     */
    private String siteIntroduction;
    /**
     * 站长名字
     */
    private String siteAuthor;

    /**
     * 站长ID
     */
    private Long  siteAuthorId;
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
     * 图片链接
     */
    private String imageUrl;

    /**
     * 开启评论
     * 0关1开
     */
    private String commentStatus;


}