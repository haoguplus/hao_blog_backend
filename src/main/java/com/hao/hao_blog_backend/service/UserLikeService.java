package com.hao.hao_blog_backend.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.UserLike;
import com.hao.hao_blog_backend.model.dto.article.ArticleIdRequest;
import jakarta.servlet.http.HttpServletRequest;

/**
* @author haogu
* @description 针对表【user_like】的数据库操作Service
* @createDate 2026-04-05 04:07:34
*/
public interface UserLikeService extends IService<UserLike> {
        /**
     * 点赞
     * @param articleIdRequest
     * @return
     */
    Boolean addArticleLike(HttpServletRequest request, ArticleIdRequest articleIdRequest);

    /**
     * 取消点赞
     * @param articleIdRequest
     * @return
     */
    Boolean removeArticleLike(HttpServletRequest request,ArticleIdRequest articleIdRequest);

    Boolean isLikeArticle(HttpServletRequest request,ArticleIdRequest articleIdRequest);

}
