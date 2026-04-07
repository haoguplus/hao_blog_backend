package com.hao.hao_blog_backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hao.hao_blog_backend.Request.DeleteRequest;
import com.hao.hao_blog_backend.Request.PageRequest;
import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.domain.BlogComment;
import com.hao.hao_blog_backend.model.domain.Postcomments;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.component.*;
import com.hao.hao_blog_backend.model.dto.posts.PostCommentPushRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostCommentQueryRequest;
import com.hao.hao_blog_backend.model.dto.vo.CommentAdminVo;
import com.hao.hao_blog_backend.model.dto.vo.CommentVo;
import com.hao.hao_blog_backend.model.dto.vo.PostCommentVo;
import com.hao.hao_blog_backend.response.BaseResponse;
import com.hao.hao_blog_backend.response.ResultUtils;
import com.hao.hao_blog_backend.service.BlogCommentLikeService;
import com.hao.hao_blog_backend.service.BlogCommentService;
import com.hao.hao_blog_backend.service.PostcommentsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class ComponentController {
    @Resource
    BlogCommentService blogCommentService;

    @Resource
    BlogCommentLikeService blogCommentLikeService;

    //注入说说评论
    @Resource
    PostcommentsService postcommentsService;

    @PostMapping("/pushComment")
    public BaseResponse<CommentVo> pushComment(HttpServletRequest request, @RequestBody ComponentPushRequest componentPushRequest) {
        ThrowUtils.ThrowIf(componentPushRequest == null, ErrorCode.PARAMS_ERROR);
        CommentVo componentVo = blogCommentService.pushComment(request, componentPushRequest);
        return ResultUtils.success(componentVo);
    }

    @GetMapping("/getArticleComment")
    public BaseResponse<Page<CommentVo>> getArticleComment(HttpServletRequest request,CommentByArticleRequest comment) {
        ThrowUtils.ThrowIf(comment == null, ErrorCode.PARAMS_ERROR);
        int current = comment.getCurrent();
        int pageSize = comment.getPageSize();
        QueryWrapper<BlogComment> blogCommentQueryWrapper = blogCommentService.queryWrapper(comment);
        Page<BlogComment> page = blogCommentService.page(new Page<>(current, pageSize), blogCommentQueryWrapper);
        Page<CommentVo> myPage = new Page<>(current, pageSize, page.getTotal());
        List<CommentVo> commentVoList = blogCommentService.getCommentVoList(page.getRecords());
        //每个CommentVo加上是否点赞
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        if(user != null) {
            //开始调用第三方表查看是否有点赞
            commentVoList = blogCommentLikeService.setCommentLike(user, commentVoList);
        }
        myPage.setRecords(commentVoList);
        return ResultUtils.success(myPage);
    }
    //点赞和取消点赞
    @PostMapping("likeComment")
    public BaseResponse<Boolean> likeComment(HttpServletRequest request, @RequestBody CommentLikeRequest commentLikeRequest) {
        ThrowUtils.ThrowIf(commentLikeRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = blogCommentLikeService.likeBlogComment(request, commentLikeRequest);
        return ResultUtils.success(b);
    }


    @GetMapping("/getALlComment")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Page<CommentAdminVo>> getALlComment(CommentQueryRequest commentQueryRequest) {
        ThrowUtils.ThrowIf(commentQueryRequest == null, ErrorCode.PARAMS_ERROR);
        int current = commentQueryRequest.getCurrent();
        int pageSize = commentQueryRequest.getPageSize();
        QueryWrapper<BlogComment> queryWrapper = blogCommentService.getQueryWrapper(commentQueryRequest);
        Page<BlogComment> page = blogCommentService.page(new Page<>(current, pageSize), queryWrapper);
        Page<CommentAdminVo> myPage = new Page<>(current, pageSize, page.getTotal());
        List<CommentAdminVo> commentAdminVoList = blogCommentService.getCommentAdminVoList(page.getRecords());
        myPage.setRecords(commentAdminVoList);
        return ResultUtils.success(myPage);
    }

    @PostMapping("/deleteComment")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteComment(@RequestBody DeleteRequest deleteRequest) {
        ThrowUtils.ThrowIf(deleteRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = blogCommentService.deleteComment(deleteRequest);
        return ResultUtils.success(b);
    }

    @PostMapping("/updateComment")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Boolean> updateComment(@RequestBody CommentUpdateRequest commentUpdateRequest) {
        ThrowUtils.ThrowIf(commentUpdateRequest == null,ErrorCode.PARAMS_ERROR);
        Boolean b = blogCommentService.updateComment(commentUpdateRequest);
        return ResultUtils.success(b);
    }

    /**
     * 下面是说说评论
     */
    @PostMapping("pushPostComment")
    public BaseResponse<PostCommentVo> pushPostComment(HttpServletRequest request, @RequestBody PostCommentPushRequest postCommentPushRequest) {
        PostCommentVo postCommentVo = postcommentsService.postComment(request, postCommentPushRequest);
        return ResultUtils.success(postCommentVo);
    }
    /**
     * 前台查看所有评论
     */
    @GetMapping("getPostCommentList")
    public BaseResponse<Page<PostCommentVo>> getPostCommentList(PostCommentQueryRequest postCommentQueryRequest) {
        int current = postCommentQueryRequest.getCurrent();
        int pageSize = postCommentQueryRequest.getPageSize();
        QueryWrapper<Postcomments> queryWrapper = postcommentsService.getQueryWrapper(postCommentQueryRequest);
        Page<Postcomments> page = postcommentsService.page(new Page<>(current, pageSize), queryWrapper);
        //创建返回page
        Page<PostCommentVo> myPage = new Page<>(current, pageSize, page.getTotal());
        List<PostCommentVo> postCommentsList = postcommentsService.getPostCommentsList(page.getRecords());
        List<PostCommentVo> postCommentVos = postcommentsService.setCommentUserList(postCommentsList);
        myPage.setRecords(postCommentVos);
        return ResultUtils.success(myPage);
    }
}
