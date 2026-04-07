package com.hao.hao_blog_backend.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.BlogCommentLike;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.component.CommentLikeRequest;
import com.hao.hao_blog_backend.model.dto.vo.CommentVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

/**
* @author haogu
* @description 针对表【blog_comment_like】的数据库操作Service
* @createDate 2026-04-05 23:42:16
*/
public interface BlogCommentLikeService extends IService<BlogCommentLike> {

    /**
     * 点赞与取消点赞
     * @param commentLikeRequest
     * @return
     */
    Boolean likeBlogComment(HttpServletRequest request, CommentLikeRequest commentLikeRequest);

    /**
     * 设置是否点赞
     * @param user
     * @param commentVoList
     * @return
     */
    List<CommentVo> setCommentLike(User user, List<CommentVo> commentVoList);


}
