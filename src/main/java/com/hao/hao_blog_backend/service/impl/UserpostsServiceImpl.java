package com.hao.hao_blog_backend.service.impl;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.hao.hao_blog_backend.Request.DeleteRequest;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.mapper.UserpostsMapper;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.domain.Userposts;
import com.hao.hao_blog_backend.model.dto.posts.PostPushRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostUpdateRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostsQueryRequest;
import com.hao.hao_blog_backend.model.dto.vo.UserPostsVo;
import com.hao.hao_blog_backend.service.BlogimagesService;
import com.hao.hao_blog_backend.service.UserpostsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
* @author haogu
* @description 针对表【userposts(用户说说表)】的数据库操作Service实现
* @createDate 2026-04-06 14:29:46
*/
@Service
public class UserpostsServiceImpl extends ServiceImpl<UserpostsMapper, Userposts>
    implements UserpostsService {
    @Resource
    BlogimagesService blogimagesService;
    @Override
    public UserPostsVo pushPosts(HttpServletRequest request, PostPushRequest postPushRequest) {
        ThrowUtils.ThrowIf(postPushRequest == null, ErrorCode.PARAMS_ERROR);
        User user = (User) request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        String content = postPushRequest.getContent();
        Userposts userposts = getUserposts(postPushRequest, content, user);
        boolean b = this.saveOrUpdate(userposts);
        ThrowUtils.ThrowIf(!b, ErrorCode.OPERATION_ERROR,"发布失败");
        return UserPostsVo.toUserPostsVo(userposts);
    }

    @Override
    public QueryWrapper<Userposts> getQueryWrapper(PostsQueryRequest postsQueryRequest) {
        ThrowUtils.ThrowIf(postsQueryRequest == null, ErrorCode.PARAMS_ERROR);
        Long id = postsQueryRequest.getId();
        String content = postsQueryRequest.getContent();
        Integer postType = postsQueryRequest.getPostType();
        String tags = postsQueryRequest.getTags();
        Integer mood = postsQueryRequest.getMood();
        Integer privacy = postsQueryRequest.getPrivacy();
        String sortField = postsQueryRequest.getSortField();
        String sortOrder = postsQueryRequest.getSortOrder();

        QueryWrapper<Userposts> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjectUtil.isNotNull(id),"id", id);
        queryWrapper.eq(ObjectUtil.isNotNull(postType),"post_type", postType);
        queryWrapper.eq(ObjectUtil.isNotNull(mood),"mood", mood);
        queryWrapper.eq(ObjectUtil.isNotNull(privacy),"privacy", privacy);
        queryWrapper.like(StrUtil.isNotBlank(tags),"tags", tags);
        queryWrapper.like(ObjectUtil.isNotNull(content),"content", content);
        queryWrapper.orderBy(StrUtil.isNotBlank(sortField),sortOrder.equals("ascend"),sortField);
        return queryWrapper;
    }

    @Override
    public UserPostsVo updatePosts(HttpServletRequest request, PostUpdateRequest postUpdateRequest) {
        ThrowUtils.ThrowIf(postUpdateRequest == null,ErrorCode.PARAMS_ERROR);
        Long id = postUpdateRequest.getId();
        String content = postUpdateRequest.getContent();
        List<String> imageList = postUpdateRequest.getImageList();
        Integer postType = postUpdateRequest.getPostType();
        List<String> tags = postUpdateRequest.getTags();
        Integer mood = postUpdateRequest.getMood();
        Integer privacy = postUpdateRequest.getPrivacy();
        Integer isTop = postUpdateRequest.getIsTop();

        Userposts userposts = new Userposts();
        userposts.setId(id);
        userposts.setContent(content);
        userposts.setPostType(postType);
        userposts.setImageList(imageList);
        userposts.setPostType(postType);
        userposts.setTags(JSONUtil.toJsonStr(tags));
        userposts.setMood(mood);
        userposts.setPrivacy(privacy);
        userposts.setIsTop(isTop);
        boolean b = this.updateById(userposts);
        ThrowUtils.ThrowIf(!b,ErrorCode.OPERATION_ERROR,"编辑失败！");
        return UserPostsVo.toUserPostsVo(userposts);
    }


    @Override
    public QueryWrapper<Userposts> getFrontQueryWrapper() {
        QueryWrapper<Userposts> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("privacy",1);
        queryWrapper.orderByDesc("createdAt");
        return queryWrapper;
    }

    @Override
    public List<UserPostsVo> getUserpostsList(List<Userposts> userpostsList) {
        if(userpostsList == null )return new ArrayList<>();
        return userpostsList.stream().map(UserPostsVo::toUserPostsVo).collect(Collectors.toList());
    }

    @Override
    public Boolean deleteUserposts(DeleteRequest deleteRequest) {
        ThrowUtils.ThrowIf(deleteRequest == null,ErrorCode.PARAMS_ERROR);
        Long id = deleteRequest.getId();
        //先查询有没有说说
        Userposts userposts = this.getById(id);
        ThrowUtils.ThrowIf(userposts == null, ErrorCode.NOT_FOUND_ERROR);
        return this.removeById(id);
    }

    @Override
    public Blogimages UploadPicture(HttpServletRequest request, MultipartFile file) {
        return blogimagesService.putImages(request, file, 4, "posts");
    }


    private static Userposts getUserposts(PostPushRequest postPushRequest, String content, User user) {
        List<String> imageList = postPushRequest.getImageList();
        Integer postType = postPushRequest.getPostType();
        List<String> tags =  postPushRequest.getTags();
        Integer mood = postPushRequest.getMood();
        Integer privacy = postPushRequest.getPrivacy();
        Integer isTop = postPushRequest.getIsTop();
        Userposts userposts = new Userposts();
        userposts.setContent(content);
        userposts.setImageList(imageList);
        userposts.setPostType(postType);
        userposts.setTags(JSONUtil.toJsonStr(tags));
        userposts.setMood(mood);
        userposts.setPrivacy(privacy);
        userposts.setIsTop(isTop);
        userposts.setUserId(user.getId());
        return userposts;
    }
}




