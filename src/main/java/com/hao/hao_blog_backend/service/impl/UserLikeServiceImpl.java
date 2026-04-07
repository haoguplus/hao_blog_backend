package com.hao.hao_blog_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.mapper.UserLikeMapper;
import com.hao.hao_blog_backend.model.domain.Article;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.domain.UserLike;
import com.hao.hao_blog_backend.model.dto.article.ArticleIdRequest;
import com.hao.hao_blog_backend.service.ArticleService;
import com.hao.hao_blog_backend.service.UserLikeService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

/**
* @author haogu
* @description 针对表【user_like】的数据库操作Service实现
* @createDate 2026-04-05 04:07:34
*/
@Service
public class UserLikeServiceImpl extends ServiceImpl<UserLikeMapper, UserLike>
    implements UserLikeService {

    @Resource
    ArticleService articleService;

    @Override
    public Boolean addArticleLike(HttpServletRequest request, ArticleIdRequest articleIdRequest) {
        Article article = articleService.getById(articleIdRequest.getArticleId());
        //需要登录用户
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        //1、判断是否登录
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR,"请先登录！");
        //2、判断文章在不在
        ThrowUtils.ThrowIf(article == null, ErrorCode.NOT_FOUND_ERROR);
        //3、判断用户有没有点赞过
        QueryWrapper<UserLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        queryWrapper.eq("article_id", article.getId());
        UserLike userLike = this.baseMapper.selectOne(queryWrapper);
        ThrowUtils.ThrowIf(userLike != null, ErrorCode.OPERATION_ERROR,"你已经点赞");
        //3、点赞成功
        UserLike userLike1 = new UserLike();
        userLike1.setUser_id(user.getId());
        userLike1.setArticle_id(article.getId());
        //4、更新保存数据
        article.setLikeCount(article.getLikeCount() + 1);
        articleService.updateById(article);
        return this.saveOrUpdate(userLike1);
    }

    @Override
    public Boolean removeArticleLike(HttpServletRequest request, ArticleIdRequest articleIdRequest) {
        Article article = articleService.getById(articleIdRequest.getArticleId());
        //需要登录用户
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        //1、判断是否登录
        ThrowUtils.ThrowIf(user == null,ErrorCode.NOT_L0GIN_ERROR,"请先登录！");
        //2、判断文章在不在
        ThrowUtils.ThrowIf(article == null, ErrorCode.NOT_FOUND_ERROR);
        //3、判断用户有没有点赞过
        QueryWrapper<UserLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        queryWrapper.eq("article_id", article.getId());
        UserLike userLike = this.baseMapper.selectOne(queryWrapper);

        ThrowUtils.ThrowIf(userLike == null,ErrorCode.OPERATION_ERROR,"没有可取消的点赞");
        //4、更新保存数据
        article.setLikeCount(article.getLikeCount() - 1);
        articleService.updateById(article);
        return this.remove(queryWrapper);
    }

    @Override
    public Boolean isLikeArticle(HttpServletRequest request, ArticleIdRequest articleIdRequest) {
        Article article = articleService.getById(articleIdRequest.getArticleId());
        //需要登录用户
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        //1、判断是否登录
        if(user == null || article == null)return false;
        //3、判断用户有没有点赞过
        QueryWrapper<UserLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        queryWrapper.eq("article_id", article.getId());
        UserLike userLike = this.baseMapper.selectOne(queryWrapper);
        return userLike != null;
    }


}




