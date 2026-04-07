package com.hao.hao_blog_backend.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.hao.hao_blog_backend.Request.PageRequest;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.mapper.PostcommentsMapper;
import com.hao.hao_blog_backend.model.domain.Postcomments;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.domain.Userposts;
import com.hao.hao_blog_backend.model.dto.posts.PostCommentPushRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostCommentQueryRequest;
import com.hao.hao_blog_backend.model.dto.vo.PostCommentVo;
import com.hao.hao_blog_backend.model.dto.vo.UserVo;
import com.hao.hao_blog_backend.service.PostcommentsService;
import com.hao.hao_blog_backend.service.UserService;
import com.hao.hao_blog_backend.service.UserpostsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author haogu
* @description 针对表【postcomments(说说评论表)】的数据库操作Service实现
* @createDate 2026-04-06 14:30:01
*/
@Service
public class PostcommentsServiceImpl extends ServiceImpl<PostcommentsMapper, Postcomments>
    implements PostcommentsService {

    @Resource
    private UserService userService;

    @Resource
    UserpostsService userpostsService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostCommentVo postComment(HttpServletRequest request, PostCommentPushRequest postCommentPushRequest) {
        ThrowUtils.ThrowIf(postCommentPushRequest == null, ErrorCode.PARAMS_ERROR);
        Long postId = postCommentPushRequest.getPostId();
        Long replyId = postCommentPushRequest.getReplyId();
        String content = postCommentPushRequest.getContent();
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        ThrowUtils.ThrowIf(StrUtil.isBlank(content), ErrorCode.PARAMS_ERROR,"内容不能为空");
        //判断说说是否存在
        Userposts userposts = userpostsService.getById(postId);
        ThrowUtils.ThrowIf(userposts == null, ErrorCode.NOT_FOUND_ERROR,"说说不存在");

        Postcomments postcomments = new Postcomments();
        postcomments.setContent(content);
        postcomments.setPostId(postId);
        postcomments.setUserId(user.getId());
        postcomments.setReplyId(replyId);
        boolean b = this.saveOrUpdate(postcomments);
        //说说评论加1
        userposts.setCommentCount(userposts.getCommentCount() + 1);
        userpostsService.updateById(userposts);
        ThrowUtils.ThrowIf(!b, ErrorCode.OPERATION_ERROR,"发布评论失败");
        PostCommentVo commentVo = PostCommentVo.toCommentVo(postcomments);
        return setCommentUser(commentVo);
    }

    @Override
    public List<PostCommentVo> getPostCommentsList(List<Postcomments> postcomments) {
        if (postcomments == null || postcomments.isEmpty()) return new ArrayList<>();
        List<PostCommentVo> list = postcomments.stream().map(PostCommentVo::toCommentVo).toList();
        return list;
    }

    @Override
    public QueryWrapper<Postcomments> getQueryWrapper(PostCommentQueryRequest postCommentQueryRequest) {
        String sortField = postCommentQueryRequest.getSortField();
        String sortOrder = postCommentQueryRequest.getSortOrder();
        Long postId = postCommentQueryRequest.getPostId();
        QueryWrapper<Postcomments> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(postId),"postId",postId);
//        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField),sortOrder.equals("descend"),sortField);
        queryWrapper.orderByAsc("createdAt");
        return queryWrapper;
    }

    @Override
    public List<PostCommentVo> setCommentUserList(List<PostCommentVo> postCommentVo) {
        //1、查找出所有的userid
        Set<Long> userIds = postCommentVo.stream().map(PostCommentVo::getUserId).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return postCommentVo;
        }
        //2、查出所有User
        Map<Long, List<User>> userCollect = userService.listByIds(userIds).stream().collect(Collectors.groupingBy(User::getId));
        //3、循环list，获取出userid,然后根据userid找到User 拼接上去
        postCommentVo.forEach(postcomment -> {
            Long userId = postcomment.getUserId();
            User user = null;
            if (userCollect.containsKey(userId)) {
                user = userCollect.get(userId).get(0);
            }
            postcomment.setUser(UserVo.userToUserVo(user));
        });
        return postCommentVo;
    }

    public PostCommentVo setCommentUser(PostCommentVo postCommentVo) {
        Long userId = postCommentVo.getUserId();
        User user = userService.getById(userId);
        postCommentVo.setUser(UserVo.userToUserVo(user));
        return postCommentVo;
    }

}




