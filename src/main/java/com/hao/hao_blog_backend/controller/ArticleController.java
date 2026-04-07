package com.hao.hao_blog_backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.ArticleConstan;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.domain.Article;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.dto.article.*;
import com.hao.hao_blog_backend.model.dto.file.UploadPictureRequest;
import com.hao.hao_blog_backend.model.dto.vo.*;
import com.hao.hao_blog_backend.response.BaseResponse;
import com.hao.hao_blog_backend.response.ResultUtils;
import com.hao.hao_blog_backend.service.ArticleService;
import com.hao.hao_blog_backend.service.UserLikeService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/article")
public class ArticleController {

    @Resource
    private ArticleService articleService;
    @Resource
    private UserLikeService userLikeService;

    @GetMapping("getCategoriesAndTags")
    public BaseResponse<ArticleCategoriesAndTags> getCategoriesAndTages() {
        ArticleCategoriesAndTags articleCategoriesAndTags = new ArticleCategoriesAndTags();
        articleCategoriesAndTags.setCategories(ArticleConstan.CATEGORIES);
        articleCategoriesAndTags.setTags(ArticleConstan.TAGS);
        return ResultUtils.success(articleCategoriesAndTags);
    }



    @PostMapping("pushArticle")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<ArticleAdminVo> pushArticle(HttpServletRequest request, @RequestBody ArticlePushRequest articlePushRequest) {
        ArticleAdminVo articleVo = articleService.pushArticle(request, articlePushRequest);
        return ResultUtils.success(articleVo);
    }

//    @GetMapping("getArticleById")
//    public BaseResponse<ArticleVo> getArticleById(long id) {
//        ArticleVo articleVo = articleService.getArticleById(id);
//        return ResultUtils.success(articleVo);
//    }

    @PostMapping("getArticleAdminList")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Page<ArticleAdminVo>> getArticleAdminList(@RequestBody ArticleQueryRequest articleQueryRequest) {
        ThrowUtils.ThrowIf(articleQueryRequest == null, ErrorCode.PARAMS_ERROR);
        int current = articleQueryRequest.getCurrent();
        int pageSize = articleQueryRequest.getPageSize();
        QueryWrapper<Article> queryWrapper = articleService.getQueryWrapper(articleQueryRequest);
        Page<Article> page = articleService.page(new Page<>(current, pageSize), queryWrapper);
        Page<ArticleAdminVo> articleAdminVoPage = new Page<>(current, pageSize, page.getTotal());
        List<ArticleAdminVo> articleAdminList = articleService.getArticleAdminList(page.getRecords());
        articleAdminVoPage.setRecords(articleAdminList);
        return ResultUtils.success(articleAdminVoPage);
    }

    //修改文章
    @PostMapping("editArticle")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<ArticleAdminVo> editArticle(HttpServletRequest request, @RequestBody ArticleEditRequest articleEditRequest) {
        ArticleAdminVo articleVo = articleService.editArticle(request, articleEditRequest);
        return ResultUtils.success(articleVo);
    }

    //删除文章
    @PostMapping("deleteArticle")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Boolean> deleteArticle(@RequestBody ArticleDeleteRequest articleDeleteRequest) {
        Boolean b = articleService.deleteArticle(articleDeleteRequest);
        return ResultUtils.success(b);
    }

    //上传封面
    @PostMapping("/uploadCover")
    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
    public BaseResponse<Blogimages> pushImage(HttpServletRequest request, @RequestPart("file") MultipartFile file) throws IOException {
        ThrowUtils.ThrowIf(file == null, ErrorCode.PARAMS_ERROR);
        Blogimages blogimages = articleService.UploadCover(request,file);
        return ResultUtils.success(blogimages);
    }

    /**
     * 公共方法
     */

    @GetMapping("getArticleList")
    public BaseResponse<Page<ArticleVo>> getArticleList(ArticleQueryRequest articleQueryRequest) {
        ThrowUtils.ThrowIf(articleQueryRequest == null, ErrorCode.PARAMS_ERROR);
        int current = articleQueryRequest.getCurrent();
        int pageSize = articleQueryRequest.getPageSize();
        QueryWrapper<Article> queryWrapper = articleService.getMyQueryWrapper(articleQueryRequest);
        return getPageBaseResponse(current, pageSize, queryWrapper);
    }

    @GetMapping("getArticleDetail")
    public BaseResponse<ArticleVo> getArticleDetail(HttpServletRequest request,ArticleDetailRequest articleDetailRequest) {
        ThrowUtils.ThrowIf(articleDetailRequest == null, ErrorCode.PARAMS_ERROR);
        ArticleVo article = articleService.getArticle(request, articleDetailRequest);
        return ResultUtils.success(article);
    }

    @PostMapping("getArticlePassDetail")
    public BaseResponse<ArticleVo> getArticlePassDetail(@RequestBody ArticleDetailPasswordRequest articleDetailPasswordRequest) {
        ThrowUtils.ThrowIf(articleDetailPasswordRequest == null, ErrorCode.PARAMS_ERROR);
        ArticleVo articleDetail = articleService.getArticleDetail(articleDetailPasswordRequest);
        return ResultUtils.success(articleDetail);
    }

    @PostMapping("getSearchArticle")
    public BaseResponse<Page<ArticleVo>> getSearchArticle(@RequestBody ArticleSearchRequest articleSearchRequest) {
        ThrowUtils.ThrowIf(articleSearchRequest == null, ErrorCode.PARAMS_ERROR);
        int current = articleSearchRequest.getCurrent();
        int pageSize = articleSearchRequest.getPageSize();
        QueryWrapper<Article> searchQueryWrapper = articleService.getSearchQueryWrapper(articleSearchRequest);
        return getPageBaseResponse(current, pageSize, searchQueryWrapper);
    }
    @PostMapping("addBrowse")
    public BaseResponse<Boolean> addBrowse(@RequestBody ArticleIdRequest articleIdRequest) {
        ThrowUtils.ThrowIf(articleIdRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = articleService.addBrowse(articleIdRequest);
        return ResultUtils.success(b);
    }
    @PostMapping("addArticleLikeCount")
    public BaseResponse<Boolean> addArticleLikeCount(HttpServletRequest request,@RequestBody ArticleIdRequest articleIdRequest) {
        ThrowUtils.ThrowIf(articleIdRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = userLikeService.addArticleLike(request, articleIdRequest);
        return ResultUtils.success(b);
    }

    @PostMapping("removeArticleLikeCount")
    public BaseResponse<Boolean> removeArticleLikeCount(HttpServletRequest request,@RequestBody ArticleIdRequest articleIdRequest) {
        ThrowUtils.ThrowIf(articleIdRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = userLikeService.removeArticleLike(request, articleIdRequest);
        return ResultUtils.success(b);
    }

    @GetMapping("isLikeArticle")
    public BaseResponse<Boolean> isLikeArticle(HttpServletRequest request,ArticleIdRequest articleIdRequest) {
        ThrowUtils.ThrowIf(articleIdRequest == null, ErrorCode.PARAMS_ERROR);
        Boolean b = userLikeService.isLikeArticle(request, articleIdRequest);
        return ResultUtils.success(b);
    }
    private BaseResponse<Page<ArticleVo>> getPageBaseResponse(int current, int pageSize, QueryWrapper<Article> searchQueryWrapper) {
        Page<Article> page = articleService.page(new Page<>(current, pageSize), searchQueryWrapper);
        Page<ArticleVo> articleVoPage = new Page<>(current, pageSize, page.getTotal());
        List<ArticleVo> myArticleList = articleService.getMyArticleList(page.getRecords());
        articleVoPage.setRecords(myArticleList);
        return ResultUtils.success(articleVoPage);
    }





}
