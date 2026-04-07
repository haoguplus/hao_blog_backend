package com.hao.hao_blog_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.Request.PageRequest;
import com.hao.hao_blog_backend.model.domain.Postcomments;
import com.hao.hao_blog_backend.model.dto.posts.PostCommentPushRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostCommentQueryRequest;
import com.hao.hao_blog_backend.model.dto.vo.PostCommentVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;


/**
* @author haogu
* @description 针对表【postcomments(说说评论表)】的数据库操作Service
* @createDate 2026-04-06 14:30:01
*/
public interface PostcommentsService extends IService<Postcomments> {
    /**
     * 发布评论
     * @param request
     * @param postCommentPushRequest
     * @return
     */
    PostCommentVo postComment(HttpServletRequest request, PostCommentPushRequest postCommentPushRequest);

    /**
     * 获取说说评论列表
     * @param postcomments
     * @return
     */
    List<PostCommentVo> getPostCommentsList(List<Postcomments> postcomments);

    /**
     * 获取查询
     * @param postCommentQueryRequest
     * @return
     */
    QueryWrapper<Postcomments> getQueryWrapper(PostCommentQueryRequest postCommentQueryRequest);


    List<PostCommentVo> setCommentUserList(List<PostCommentVo> postCommentVo);
}
