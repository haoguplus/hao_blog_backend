package com.hao.hao_blog_backend.service;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.Request.DeleteRequest;
import com.hao.hao_blog_backend.model.domain.BlogComment;
import com.hao.hao_blog_backend.model.dto.article.ArticleIdRequest;
import com.hao.hao_blog_backend.model.dto.component.CommentByArticleRequest;
import com.hao.hao_blog_backend.model.dto.component.CommentQueryRequest;
import com.hao.hao_blog_backend.model.dto.component.CommentUpdateRequest;
import com.hao.hao_blog_backend.model.dto.component.ComponentPushRequest;
import com.hao.hao_blog_backend.model.dto.vo.CommentAdminVo;
import com.hao.hao_blog_backend.model.dto.vo.CommentVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
* @author haogu
* @description 针对表【blog_comment(文章评论表)】的数据库操作Service
* @createDate 2026-04-05 17:31:53
*/
public interface BlogCommentService extends IService<BlogComment> {
    /**
     * 发布评论
     * @param httpServletRequest
     * @param componentPushRequest
     * @return
     */
    CommentVo pushComment(HttpServletRequest httpServletRequest, ComponentPushRequest componentPushRequest);

    /**
     * 查询文章所有评论
     * @param commentByArticleRequest
     * @return
     */
    QueryWrapper<BlogComment> queryWrapper(CommentByArticleRequest commentByArticleRequest);

    /**
     * 返回前台的list
     * @param blogCommentList
     * @return
     */
    List<CommentVo> getCommentVoList(List<BlogComment> blogCommentList);

    /**
     * 管理员筛选查询
     * @param commentQueryRequest
     * @return
     */
    QueryWrapper<BlogComment> getQueryWrapper(CommentQueryRequest commentQueryRequest);

    /**
     * 返回后台列表
     * @param blogCommentList
     * @return
     */
    List<CommentAdminVo> getCommentAdminVoList(List<BlogComment> blogCommentList);

    /**
     * 删除评论
     * @param deleteRequest
     * @return
     */
    Boolean deleteComment(DeleteRequest deleteRequest);

    /**
     * 修改评论状态
     * @param commentUpdateRequest
     * @return
     */
    Boolean updateComment(CommentUpdateRequest commentUpdateRequest);
}
