package com.hao.hao_blog_backend.model.dto.article;

import lombok.Data;

@Data
public class ArticleEditRequest {
    private Long id;
    /**
     * 封面图
     */
    private String coverImage;
    /**
     * 文章标题
     */
    private String title;

    /**
     * 摘要
     */
    private String summary;

    /**
     * 内容
     */
    private String content;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 文章标签，存储JSON数组：["Java","SpringBoot","MySQL"]
     */
    private Integer[] tags;


    /**
     * 0草稿 1已发布 2下架 3待审核
     */
    private Integer status;

    /**
     * 是否置顶
     */
    private Integer isTop;

    /**
     * 是否热门
     */
    private Integer isHot;

    /**
     * 是否开启评论：0关闭 1开启
     */
    private Integer isComment;

    /**
     * 是否加密：0不加密 1加密
     */
    private Integer isEncrypt;

    /**
     * 加密密码
     */
    private String encryptPwd;

    /**
     * SEO标题
     */
    private String seoTitle;

    /**
     * SEO关键词
     */
    private String seoKeywords;

    /**
     * SEO描述
     */
    private String seoDescription;
}
