package com.hao.hao_blog_backend.model.dto.vo;

import cn.hutool.json.JSONUtil;
import com.hao.hao_blog_backend.model.domain.Article;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.Date;
import java.util.List;

@Data
public class ArticleVo {
    private Long id;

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
     * 封面图
     */
    private String coverImage;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 文章标签，存储JSON数组：["Java","SpringBoot","MySQL"]
     */
    private List<TagsVo> tags;

    /**
     * 作者ID
     */
    private Long userId;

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

    /**
     * 浏览量
     */
    private Integer viewCount;

    /**
     * 点赞数
     */
    private Integer likeCount;

    /**
     * 评论数
     */
    private Integer commentCount;

    /**
     * 发布时间
     */
    private Date publishTime;


    /**
     * 更新时间
     */
    private Date updateTime;

    public static ArticleVo voToArticle(ArticleVo articleVo) {
        if (articleVo == null) return null;
        Article article = new Article();
        BeanUtils.copyProperties(articleVo, article);
        article.setTags(JSONUtil.toJsonStr(articleVo.getTags()));
        return articleVo;
    }

    public static ArticleVo articleToVo(Article article) {
        if (article == null) return null;
        ArticleVo articleVo = new ArticleVo();
        BeanUtils.copyProperties(article, articleVo);
        articleVo.setTags(JSONUtil.toList(article.getTags(), TagsVo.class));
        return articleVo;
    }

}
