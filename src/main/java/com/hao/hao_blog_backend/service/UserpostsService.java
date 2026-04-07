package com.hao.hao_blog_backend.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.Request.DeleteRequest;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.Userposts;
import com.hao.hao_blog_backend.model.dto.posts.PostPushRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostUpdateRequest;
import com.hao.hao_blog_backend.model.dto.posts.PostsQueryRequest;
import com.hao.hao_blog_backend.model.dto.vo.UserPostsVo;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


/**
* @author haogu
* @description 针对表【userposts(用户说说表)】的数据库操作Service
* @createDate 2026-04-06 14:29:46
*/
public interface UserpostsService extends IService<Userposts> {

    /**
     * 发布说说
     * @param request
     * @param postPushRequest
     * @return
     */
    UserPostsVo pushPosts(HttpServletRequest request, PostPushRequest postPushRequest);

    /**
     * 筛选查询
     * @param postsQueryRequest
     * @return
     */
    QueryWrapper<Userposts> getQueryWrapper(PostsQueryRequest postsQueryRequest);

    /**
     * 编辑说说
     * @param request
     * @param postUpdateRequest
     * @return
     */
    UserPostsVo updatePosts(HttpServletRequest request, PostUpdateRequest postUpdateRequest);

    /**
     * 前端查询
     * @return
     */
    QueryWrapper<Userposts> getFrontQueryWrapper();
    /**
     * 返回listVo 类
     * @param userpostsList
     * @return
     */
    List<UserPostsVo> getUserpostsList(List<Userposts> userpostsList);

    /**
     * 删除
     * @param deleteRequest
     * @return
     */
    Boolean deleteUserposts(DeleteRequest deleteRequest);

    /**
     * 说说配图上传
     * @param request
     * @param file
     * @return
     */
    Blogimages UploadPicture(HttpServletRequest request, MultipartFile file);
}
