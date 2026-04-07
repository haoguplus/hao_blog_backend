package com.hao.hao_blog_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.mapper.PostlikesMapper;
import com.hao.hao_blog_backend.model.domain.Postlikes;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.domain.Userposts;
import com.hao.hao_blog_backend.model.dto.posts.PostLikeRequest;
import com.hao.hao_blog_backend.model.dto.vo.UserPostsVo;
import com.hao.hao_blog_backend.service.PostlikesService;
import com.hao.hao_blog_backend.service.UserpostsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
* @author haogu
* @description 针对表【postlikes(说说点赞表)】的数据库操作Service实现
* @createDate 2026-04-06 14:30:06
*/
@Service
public class PostlikesServiceImpl extends ServiceImpl<PostlikesMapper, Postlikes>
    implements PostlikesService {
    @Resource
    private UserpostsService userpostsService;
    @Override
    public List<UserPostsVo> getUserPostsVoList(User user, List<Userposts> userposts) {
        if(userposts==null)return new ArrayList<>();
        List<UserPostsVo> list = userposts.stream().map(UserPostsVo::toUserPostsVo).toList();

        if(user != null){
            //判断登录用户是否已经点赞
            //1
            Set<Long> postIds = list.stream().map(UserPostsVo::getId).collect(Collectors.toSet());
            //2、配合UserId 查出所有关联中间表
            QueryWrapper<Postlikes> wrapper = new QueryWrapper<>();
            wrapper.eq("userId", user.getId());
            wrapper.in("postId",postIds);
            List<Postlikes> postlikesList = this.baseMapper.selectList(wrapper);
            //3 获取出所有相关的postId
            Set<Long> collect = postlikesList.stream().map(Postlikes::getPostId).collect(Collectors.toSet());
            list.forEach(userPostsVo -> {
                Long id = userPostsVo.getId();
                userPostsVo.setIsLike(collect.contains(id));
            });
        }
        return list;

    }

    @Override
    @Transactional
    public Boolean likePost(HttpServletRequest request, PostLikeRequest postLikeRequest) {
        ThrowUtils.ThrowIf(postLikeRequest == null,ErrorCode.PARAMS_ERROR);
        // 1. 判断登录
        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        Long userId = user.getId();
        // 2. 获取参数
        Long postId = postLikeRequest.getPostId();
        // 3. 判断说说是否存在
        Userposts userPosts = userpostsService.getById(postId);
        ThrowUtils.ThrowIf(userPosts == null, ErrorCode.NOT_FOUND_ERROR,"说说不存在！");
        //4、查询是否已经点赞
        QueryWrapper<Postlikes> wrapper = new QueryWrapper<>();
        wrapper.eq("userId", userId);
        wrapper.eq("postId", postId);
        Postlikes postlikes = this.baseMapper.selectOne(wrapper);

        if(postlikes==null){
            //点赞
            postlikes = new Postlikes();
            postlikes.setPostId(postId);
            postlikes.setUserId(userId);
            this.baseMapper.insert(postlikes);
            //说说点赞加一
            userPosts.setLikeCount(userPosts.getLikeCount()+1);
            userpostsService.updateById(userPosts);
        }else{
            //取消点赞
            this.removeById(postlikes);
            //点赞减一
            int newLikeCount = Math.max(userPosts.getLikeCount() - 1, 0);
            userPosts.setLikeCount(newLikeCount);
            userpostsService.updateById(userPosts);
        }

        return true;
    }
}




