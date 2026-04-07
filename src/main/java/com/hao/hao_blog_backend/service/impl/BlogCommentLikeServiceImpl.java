package com.hao.hao_blog_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.BusinessException;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.mapper.BlogCommentLikeMapper;
import com.hao.hao_blog_backend.model.domain.Article;
import com.hao.hao_blog_backend.model.domain.BlogComment;
import com.hao.hao_blog_backend.model.domain.BlogCommentLike;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.component.CommentLikeRequest;
import com.hao.hao_blog_backend.model.dto.vo.CommentVo;
import com.hao.hao_blog_backend.service.ArticleService;
import com.hao.hao_blog_backend.service.BlogCommentLikeService;
import com.hao.hao_blog_backend.service.BlogCommentService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author haogu
* @description 针对表【blog_comment_like】的数据库操作Service实现
* @createDate 2026-04-05 23:42:16
*/
@Service
public class BlogCommentLikeServiceImpl extends ServiceImpl<BlogCommentLikeMapper, BlogCommentLike>
    implements BlogCommentLikeService {

    @Resource
    private ArticleService articleService;
    @Resource
    private BlogCommentService blogCommentService;

    @Override
    @Transactional // 必须加事务！
    public Boolean likeBlogComment(HttpServletRequest request, CommentLikeRequest commentLikeRequest) {
        // 1. 判断登录
        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        Long userId = user.getId();

        // 2. 获取参数
        Long commentId = commentLikeRequest.getCommentId();
        Long articleId = commentLikeRequest.getArticleId();

        // 3. 判断文章是否存在 & 是否开启评论
        Article article = articleService.getById(articleId);
        ThrowUtils.ThrowIf(article == null || article.getIsComment() != 1,
                ErrorCode.OPERATION_ERROR, "文章不存在或评论未开启");
        // 4. 判断评论是否存在 & 状态正常
        BlogComment comment = blogCommentService.getById(commentId);
        ThrowUtils.ThrowIf(comment == null || comment.getStatus() != 0,
                ErrorCode.OPERATION_ERROR, "评论不存在");

        // 5. 查询是否已经点赞
        QueryWrapper<BlogCommentLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("comment_id", commentId);
        queryWrapper.eq("user_id", userId);
        BlogCommentLike blogCommentLike = this.baseMapper.selectOne(queryWrapper);

        if (blogCommentLike == null) {
            // ======================
            // 执行点赞
            // ======================
            blogCommentLike = new BlogCommentLike();
            blogCommentLike.setComment_id(commentId); // 驼峰规范
            blogCommentLike.setUser_id(user.getId());
            this.save(blogCommentLike);

            // 评论点赞数 +1
            comment.setLikeCount(comment.getLikeCount() + 1);
            blogCommentService.updateById(comment);

        } else {
            // ======================
            // 取消点赞
            // ======================
            // 删除点赞记录（根据点赞记录ID删！）
            this.removeById(blogCommentLike.getId());
            // 点赞数 -1，且不能小于0
            int newLikeCount = Math.max(comment.getLikeCount() - 1, 0);
            comment.setLikeCount(newLikeCount);
            blogCommentService.updateById(comment);
        }

        return true;
    }

    @Override
    public List<CommentVo> setCommentLike(User user, List<CommentVo> commentVoList) {
        //1、查出所有commentid
        Set<Long> commentIds = commentVoList.stream().map(CommentVo::getId).collect(Collectors.toSet());
        //2、配合UserId 查出所有关联中间表
        QueryWrapper<BlogCommentLike> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", user.getId());
        queryWrapper.in("comment_id", commentIds);
        List<BlogCommentLike> blogCommentLikes = this.baseMapper.selectList(queryWrapper);
        //3、获取存在关联的所有commentid
        Set<Long> comids = blogCommentLikes.stream().map(BlogCommentLike::getComment_id).collect(Collectors.toSet());
        commentVoList.forEach(commentVo -> {
            Long commentId = commentVo.getId();
            if(comids.contains(commentId)) {
                commentVo.setIsLike(true);
            }else{
                commentVo.setIsLike(false);
            }
        });

        return commentVoList;
    }
}




