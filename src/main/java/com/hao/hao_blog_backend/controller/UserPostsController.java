package com.hao.hao_blog_backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hao.hao_blog_backend.Request.DeleteRequest;
import com.hao.hao_blog_backend.Request.PageRequest;
import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.domain.Userposts;
import com.hao.hao_blog_backend.model.dto.posts.PostLikeRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostPushRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostUpdateRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostsQueryRequest;
import com.hao.hao_blog_backend.model.dto.user.UserUpdateRequest;
import com.hao.hao_blog_backend.model.dto.vo.PostPublicData;
import com.hao.hao_blog_backend.model.dto.vo.UserPostsVo;
import com.hao.hao_blog_backend.response.BaseResponse;
import com.hao.hao_blog_backend.response.ResultUtils;
import com.hao.hao_blog_backend.service.PostcommentsService;
import com.hao.hao_blog_backend.service.PostlikesService;
import com.hao.hao_blog_backend.service.UserpostsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/posts")
public class UserPostsController {
    @Resource
    UserpostsService userpostsService;

    @Resource
    PostlikesService postlikesService;

    @Resource
    PostcommentsService postcommentsService;

    @PostMapping("/pushPosts")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<UserPostsVo> pushPosts(HttpServletRequest request, @RequestBody PostPushRequest postPushRequest) {
        UserPostsVo userPostsVo = userpostsService.pushPosts(request, postPushRequest);
        return ResultUtils.success(userPostsVo);

    }

    @PostMapping("/getPostsList")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Page<UserPostsVo>> getPostsList(@RequestBody PostsQueryRequest queryRequest) {
        int pageSize = queryRequest.getPageSize();
        int current = queryRequest.getCurrent();
        QueryWrapper<Userposts> queryWrapper = userpostsService.getQueryWrapper(queryRequest);
        Page<Userposts> page = userpostsService.page(new Page<>(current, pageSize), queryWrapper);
        Page<UserPostsVo> postsVoPage = new Page<>(current, pageSize, page.getTotal());
        List<UserPostsVo> userpostsList = userpostsService.getUserpostsList(page.getRecords());
        postsVoPage.setRecords(userpostsList);
        return ResultUtils.success(postsVoPage);
    }
    @PostMapping("updatePost")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<UserPostsVo> updatePost(HttpServletRequest request,@RequestBody PostUpdateRequest postUpdateRequest) {
        UserPostsVo userPostsVo = userpostsService.updatePosts(request, postUpdateRequest);
        return ResultUtils.success(userPostsVo);
    }

    @PostMapping("deletePost")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Boolean> deletePost(HttpServletRequest request,@RequestBody DeleteRequest deleteRequest) {
        Boolean b = userpostsService.deleteUserposts(deleteRequest);
        return ResultUtils.success(b);
    }


    //上传封面
    @PostMapping("/uploadPicture")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Blogimages> pushImage(HttpServletRequest request, @RequestPart("file") MultipartFile file) throws IOException {
        ThrowUtils.ThrowIf(file == null, ErrorCode.PARAMS_ERROR);
        Blogimages blogimages = userpostsService.UploadPicture(request, file);
        return ResultUtils.success(blogimages);
    }

    @GetMapping("/getPostsPublicData")
    public BaseResponse<PostPublicData> getPostsPublicData() {
        PostPublicData postPublicData = new PostPublicData();
        HashMap<Integer,String> map = new HashMap<>();
        map.put(1,"图文");
        map.put(2,"视频");
        HashMap<Integer,String> map2 = new HashMap<>();
        map2.put(0,null);
        map2.put(1,"开心");
        map2.put(2,"难过");
        map2.put(3,"激动");
        map2.put(4,"平静");
        map2.put(5,"失落");
        map2.put(6,"治愈");
        HashMap<Integer,String> map3 = new HashMap<>();
        map3.put(1,"公开");
        map3.put(2,"私密");
        postPublicData.setPostType(map);
        postPublicData.setMood(map2);
        postPublicData.setPrivacy(map3);
        return ResultUtils.success(postPublicData);

    }
    @GetMapping("getFrontPostslist")
    public BaseResponse<Page<UserPostsVo>> getFrontPostsList(HttpServletRequest request,PageRequest pageRequest) {
        int current = pageRequest.getCurrent();
        int pageSize = pageRequest.getPageSize();
        QueryWrapper<Userposts> frontQueryWrapper = userpostsService.getFrontQueryWrapper();
        Page<Userposts> page = userpostsService.page(new Page<>(current, pageSize), frontQueryWrapper);
        Page<UserPostsVo> objectPage = new Page<>(current, pageSize, page.getTotal());
        //获取登录用户作为参数
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        List<UserPostsVo> userPostsVoList = postlikesService.getUserPostsVoList(user,page.getRecords());
        objectPage.setRecords(userPostsVoList);
        return ResultUtils.success(objectPage);
    }

    @PostMapping("likePost")
    public BaseResponse<Boolean> likePost(HttpServletRequest request,@RequestBody PostLikeRequest postLikeRequest) {
        Boolean b = postlikesService.likePost(request, postLikeRequest);
        return ResultUtils.success(b);
    }

}
