package com.hao.hao_blog_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.Article;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.dto.article.*;
import com.hao.hao_blog_backend.model.dto.vo.ArticleAdminVo;
import com.hao.hao_blog_backend.model.dto.vo.ArticleVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


/**
* @author haogu
* @description 针对表【article(文章表)】的数据库操作Service
* @createDate 2026-04-02 14:30:55
*/
public interface ArticleService extends IService<Article> {
    /**
     * 发布文章 管理
     *
     * @param request
     * @param articlePushRequest
     * @return
     */
    ArticleAdminVo pushArticle(HttpServletRequest request, ArticlePushRequest articlePushRequest);

    /**
     * 管理员修改文章
     *
     * @param request
     * @param articleEditRequest
     * @return
     */
    ArticleAdminVo editArticle(HttpServletRequest request, ArticleEditRequest articleEditRequest);

    /**
     * 文章筛选查询 /.管理员
     *
     * @param articleQueryRequest
     * @return
     */
    QueryWrapper<Article> getQueryWrapper(ArticleQueryRequest articleQueryRequest);

    /**
     * 管理查看文章列表
     *
     * @param articleList
     * @return
     */
    List<ArticleAdminVo> getArticleAdminList(List<Article> articleList);

    /**
     * 删除文章
     *
     * @param articleDeleteRequest
     * @return
     */
    Boolean deleteArticle(ArticleDeleteRequest articleDeleteRequest);


    /**
     * 普通用户
     */
    /**
     * 前台筛选查询
     *
     * @param articleQueryRequest
     * @return
     */
    QueryWrapper<Article> getMyQueryWrapper(ArticleQueryRequest articleQueryRequest);

    /**
     * 前台文章列表页
     */
    List<ArticleVo> getMyArticleList(List<Article> articleList);

    /**
     * 获取文章详情
     *
     * @param request
     * @param articleDetailRequest
     * @return
     */
    ArticleVo getArticle(HttpServletRequest request, ArticleDetailRequest articleDetailRequest);

    /**
     * 输入密码查看详情
     *
     * @param articleDetailPasswordRequest
     * @return
     */
    ArticleVo getArticleDetail(ArticleDetailPasswordRequest articleDetailPasswordRequest);

    /**
     * 搜索筛选查询
     *
     * @param articleSearchRequest
     * @return
     */
    QueryWrapper<Article> getSearchQueryWrapper(ArticleSearchRequest articleSearchRequest);

    /**
     * 增加浏览量
     *
     * @param articleIdRequest
     * @return
     */
    Boolean addBrowse(ArticleIdRequest articleIdRequest);

    Blogimages UploadCover(HttpServletRequest request, MultipartFile file) throws IOException;
}