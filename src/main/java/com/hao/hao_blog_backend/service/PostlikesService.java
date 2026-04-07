package com.hao.hao_blog_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.Postlikes;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.domain.Userposts;
import com.hao.hao_blog_backend.model.dto.posts.PostLikeRequest;
import com.hao.hao_blog_backend.model.dto.vo.UserPostsVo;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;


/**
* @author haogu
* @description 针对表【postlikes(说说点赞表)】的数据库操作Service
* @createDate 2026-04-06 14:30:06
*/
public interface PostlikesService extends IService<Postlikes> {
    List<UserPostsVo> getUserPostsVoList(User user, List<Userposts> userposts);

    Boolean likePost(HttpServletRequest request, PostLikeRequest postLikeRequest);
}
