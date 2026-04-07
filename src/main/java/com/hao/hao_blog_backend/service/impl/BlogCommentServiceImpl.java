package com.hao.hao_blog_backend.service.impl;
import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.Request.DeleteRequest;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.mapper.BlogCommentMapper;
import com.hao.hao_blog_backend.model.domain.Article;
import com.hao.hao_blog_backend.model.domain.BlogComment;
import com.hao.hao_blog_backend.model.domain.BlogCommentLike;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.article.ArticleIdRequest;
import com.hao.hao_blog_backend.model.dto.component.CommentByArticleRequest;
import com.hao.hao_blog_backend.model.dto.component.CommentQueryRequest;
import com.hao.hao_blog_backend.model.dto.component.CommentUpdateRequest;
import com.hao.hao_blog_backend.model.dto.component.ComponentPushRequest;
import com.hao.hao_blog_backend.model.dto.vo.CommentAdminVo;
import com.hao.hao_blog_backend.model.dto.vo.CommentVo;
import com.hao.hao_blog_backend.model.dto.vo.UserVo;
import com.hao.hao_blog_backend.service.ArticleService;
import com.hao.hao_blog_backend.service.BlogCommentLikeService;
import com.hao.hao_blog_backend.service.BlogCommentService;
import com.hao.hao_blog_backend.service.UserService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.function.Function;
import java.util.stream.Collectors;

/**
* @author haogu
* @description 针对表【blog_comment(文章评论表)】的数据库操作Service实现
* @createDate 2026-04-05 17:31:53
*/
@Service
public class BlogCommentServiceImpl extends ServiceImpl<BlogCommentMapper, BlogComment>
    implements BlogCommentService {
    @Resource
    private ArticleService articleService;

    @Resource
    private UserService userService;

//    @Resource
//    private BlogCommentLikeService blogCommentLikeService;
    @Override
    public CommentVo pushComment(HttpServletRequest httpServletRequest, ComponentPushRequest componentPushRequest) {
        //1、判断是否登录，获取用户id
        User user = (User)httpServletRequest.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        //2、获取参数值
        Long articleId = componentPushRequest.getArticleId();
        Long replyUserId = componentPushRequest.getReplyUserId();
        Long parentId = componentPushRequest.getParentId();
        String content = componentPushRequest.getContent();
        ThrowUtils.ThrowIf(StrUtil.isBlank(content), ErrorCode.PARAMS_ERROR,"评论内容不能为空");
        //判断文章是否存在
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id",articleId);
        queryWrapper.eq("isComment",1);
        Article article = articleService.getBaseMapper().selectOne(queryWrapper);
        ThrowUtils.ThrowIf(article == null, ErrorCode.NOT_FOUND_ERROR,"文章不存在或未开启评论");
        //3、发布评论
        BlogComment blogComment = new BlogComment();
        blogComment.setContent(content);
        blogComment.setReplyUserId(replyUserId);
        blogComment.setUserId(user.getId());
        blogComment.setArticleId(articleId);
        blogComment.setParentId(parentId);
        boolean save = this.save(blogComment);
        article.setCommentCount(article.getCommentCount()+1);
        //4、更新文章评论次数
        articleService.updateById(article);
        ThrowUtils.ThrowIf(!save,ErrorCode.OPERATION_ERROR,"发布评论失败");
        return toCommentVo(blogComment);
    }

    @Override
    public QueryWrapper<BlogComment> queryWrapper(CommentByArticleRequest commentByArticleRequest) {
        //1、先查询当前文章是否开启了评论
        Article article = articleService.getById(commentByArticleRequest.getArticleId());
        ThrowUtils.ThrowIf(article == null, ErrorCode.NOT_FOUND_ERROR);
        ThrowUtils.ThrowIf(article.getIsComment() != 1, ErrorCode.NOT_FOUND_ERROR);
        //2、查询所有评论状态正常的评论
        QueryWrapper<BlogComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("articleId",commentByArticleRequest.getArticleId());
        queryWrapper.eq("status",0);
        return queryWrapper;
    }

    @Override
    public List<CommentVo> getCommentVoList(List<BlogComment> blogCommentList) {
        if(blogCommentList == null)return new ArrayList<>();
        List<CommentVo> list = blogCommentList.stream().map(this::toCommentVo).toList();
        return setCommentVoList(list);
    }

    @Override
    public QueryWrapper<BlogComment> getQueryWrapper(CommentQueryRequest commentQueryRequest) {
        //1、获取筛选参数
        Long id = commentQueryRequest.getId();
        Long articleId = commentQueryRequest.getArticleId();
        Long userId = commentQueryRequest.getUserId();
        Long replyUserId = commentQueryRequest.getReplyUserId();
        Long parentId = commentQueryRequest.getParentId();
        String content = commentQueryRequest.getContent();
        Integer status = commentQueryRequest.getStatus();
        String sortField = commentQueryRequest.getSortField();
        String sortOrder = commentQueryRequest.getSortOrder();
        //2、查询
        QueryWrapper<BlogComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(id),"id",id);
        queryWrapper.eq(ObjectUtil.isNotNull(articleId),"articleId",articleId);
        queryWrapper.eq(ObjectUtil.isNotNull(userId),"userId",userId);
        queryWrapper.eq(ObjectUtil.isNotNull(replyUserId),"replyUserId",replyUserId);
        queryWrapper.eq(ObjectUtil.isNotNull(parentId),"parentId",parentId);
        queryWrapper.eq(ObjectUtil.isNotNull(status),"status",status);
        queryWrapper.like(StrUtil.isNotBlank(content),"content",content);
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField),sortOrder.equals("ascend"),sortField);
        //3、返回
        return queryWrapper;
    }

    @Override
    public List<CommentAdminVo> getCommentAdminVoList(List<BlogComment> blogCommentList) {
        if(blogCommentList == null)return new ArrayList<>();
        return blogCommentList.stream().map(this::toCommentAdminVo).toList();
    }

    @Override
    public Boolean deleteComment(DeleteRequest deleteRequest) {
        Long id = deleteRequest.getId();
        BlogComment comment = this.getById(id);
        ThrowUtils.ThrowIf(comment == null, ErrorCode.OPERATION_ERROR,"删除评论不存在");
        boolean b = this.removeById(id);
        ThrowUtils.ThrowIf(!b,ErrorCode.OPERATION_ERROR,"删除失败");
        return b;
    }

    @Override
    public Boolean updateComment(CommentUpdateRequest commentUpdateRequest) {
        Long id = commentUpdateRequest.getId();
        BlogComment comment = this.getById(id);
        ThrowUtils.ThrowIf(comment == null, ErrorCode.OPERATION_ERROR,"操作评论不存在");
        Integer status = commentUpdateRequest.getStatus();
        ThrowUtils.ThrowIf(status != 1 && status != 0, ErrorCode.PARAMS_ERROR,"状态参数有问题");
        comment.setStatus(status);
        boolean b = this.updateById(comment);
        ThrowUtils.ThrowIf(!b,ErrorCode.OPERATION_ERROR,"操作失败");
        return b;
    }


    public CommentVo toCommentVo(BlogComment blogComment) {
        if (blogComment == null) {return null;}
        CommentVo componentVo = new CommentVo();
        BeanUtils.copyProperties(blogComment, componentVo);
//        //查找用户
//        User user = userService.getById(blogComment.getUserId());
//        //如果发布用户不存在
//        User replyUser = userService.getById(blogComment.getReplyUserId());
//        componentVo.setUser(UserVo.userToUserVo(user));
//        componentVo.setReplyUser(UserVo.userToUserVo(replyUser));
        return componentVo;
    }
//    public CommentVo toCommentVo(User loginUser,BlogComment blogComment) {
//        if (blogComment == null) {return null;}
//        CommentVo componentVo = new CommentVo();
//        BeanUtils.copyProperties(blogComment, componentVo);
//        //查找用户
//        User user = userService.getById(blogComment.getUserId());
//        //如果发布用户不存在
//        User replyUser = userService.getById(blogComment.getReplyUserId());
//        componentVo.setUser(UserVo.userToUserVo(user));
//        componentVo.setReplyUser(UserVo.userToUserVo(replyUser));
//        //判断登录用户是否点赞
//        if(loginUser != null){
//            QueryWrapper<BlogCommentLike> queryWrapper = new QueryWrapper<>();
//            queryWrapper.eq("comment_id",blogComment.getId());
//            queryWrapper.eq("user_id",loginUser.getId());
//            BlogCommentLike blogCommentLike = blogCommentLikeService.getBaseMapper().selectOne(queryWrapper);
//            componentVo.setIsLike(blogCommentLike != null);
//        }
//        return componentVo;
//    }

    public CommentAdminVo toCommentAdminVo(BlogComment blogComment) {
        if (blogComment == null) {return null;}
        CommentAdminVo commentAdminVO = new CommentAdminVo();
        BeanUtils.copyProperties(blogComment, commentAdminVO);
        //查找用户
        User user = userService.getById(blogComment.getUserId());
        //如果发布用户不存在
        User replyUser = userService.getById(blogComment.getReplyUserId());
        commentAdminVO.setUser(UserVo.userToUserVo(user));
        commentAdminVO.setReplyUser(UserVo.userToUserVo(replyUser));
        return commentAdminVO;
    }

    /**
     * 关联用户
     * @param commentVoList
     * @return
     */
    public List<CommentVo> setCommentVoList(List<CommentVo> commentVoList) {
        if (CollUtil.isEmpty(commentVoList)) {
            return new ArrayList<>();
        }
        // 1. 收集所有需要查询的用户ID（过滤null）
        Set<Long> userIds = commentVoList.stream()
                .map(CommentVo::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> replyIds = commentVoList.stream()
                .map(CommentVo::getReplyUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // 2. 批量查询并转成 ID -> User 映射（唯一映射，不用List）

        Map<Long, User> userMap;
        if(CollUtil.isNotEmpty(userIds)) {
            userMap =  userService.listByIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, Function.identity()));
        }else{
            userMap = new HashMap<>();
        }
        Map<Long, User> replyUserMap;
        if(CollUtil.isNotEmpty(replyIds)) {
            replyUserMap = userService.listByIds(replyIds).stream()
                    .collect(Collectors.toMap(User::getId, Function.identity()));
        }else{
            replyUserMap = new HashMap<>();
        }

        // 3. 赋值用户信息
        commentVoList.forEach(commentVo -> {
            // 发布评论的用户
            User user = userMap.get(commentVo.getUserId());
            commentVo.setUser(UserVo.userToUserVo(user));
            // 被回复的用户
            User replyUser = replyUserMap.get(commentVo.getReplyUserId());
            commentVo.setReplyUser(UserVo.userToUserVo(replyUser));
        });

        return commentVoList;
    }


}




