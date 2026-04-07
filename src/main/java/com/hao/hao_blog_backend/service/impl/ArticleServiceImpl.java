package com.hao.hao_blog_backend.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hao.hao_blog_backend.constan.ArticleConstan;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.manager.FileManager;
import com.hao.hao_blog_backend.mapper.ArticleMapper;
import com.hao.hao_blog_backend.model.domain.Article;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.article.*;
import com.hao.hao_blog_backend.model.dto.vo.ArticleAdminVo;
import com.hao.hao_blog_backend.model.dto.vo.ArticleVo;
import com.hao.hao_blog_backend.model.dto.vo.TagsVo;
import com.hao.hao_blog_backend.service.ArticleService;
import com.hao.hao_blog_backend.service.BlogimagesService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
* @author haogu
* @description 针对表【article(文章表)】的数据库操作Service实现
* @createDate 2026-04-02 14:30:55
*/
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article>
    implements ArticleService {

    @Resource
    FileManager fileManager;

    @Resource
    BlogimagesService blogimagesService;

    @Override
    public ArticleAdminVo pushArticle(HttpServletRequest request, ArticlePushRequest articlePushRequest) {
        ThrowUtils.ThrowIf(articlePushRequest == null, ErrorCode.PARAMS_ERROR);
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        String coverImage = articlePushRequest.getCoverImage();
        String title = articlePushRequest.getTitle(); //标题
        String summary = articlePushRequest.getSummary(); //摘要
        String content = articlePushRequest.getContent();
        Long categoryId = articlePushRequest.getCategoryId();
        Integer[] tags = articlePushRequest.getTags();
        Integer status = articlePushRequest.getStatus(); //状态 0 草稿 1 已发布
        Integer isTop = articlePushRequest.getIsTop();
        Integer isHot = articlePushRequest.getIsHot();
        Integer isComment = articlePushRequest.getIsComment(); //是否开启平
        Integer isEncrypt = articlePushRequest.getIsEncrypt(); //是否加密码
        String encryptPwd = articlePushRequest.getEncryptPwd(); //加密密码
        String seoTitle = articlePushRequest.getSeoTitle(); // seo标题
        String seoKeywords = articlePushRequest.getSeoKeywords(); //seo 关键词
        String seoDescription = articlePushRequest.getSeoDescription(); // seo 介绍
        ThrowUtils.ThrowIf(Objects.equals(title, "") || Objects.equals(content, "")
                || title == null || content == null
                , ErrorCode.PARAMS_ERROR);
        //将Tags 转化成 List<TagsVo>
        List<TagsVo> tags1 = ArticleConstan.TAGS;
        List<TagsVo> filteredTags = tags1.stream().filter(tag-> Arrays.asList(tags).contains(tag.getId())).toList();
        //存储返回
        Article article = new Article();
        article.setTitle(title);
        article.setContent(content);
        article.setUserId(user.getId());
        article.setCategoryId(categoryId);
        article.setPublishTime(DateUtil.date());
        if(summary != null)article.setSummary(summary);
        if(tags.length > 0)article.setTags(JSONUtil.toJsonStr(filteredTags));
        if(status!= null) article.setStatus(status);
        if (isTop != null) article.setIsTop(isTop);
        if (isHot != null) article.setIsHot(isHot);
        if (isComment != null) article.setIsComment(isComment);
        if (isEncrypt != null) article.setIsEncrypt(isEncrypt);
        if (encryptPwd != null) article.setEncryptPwd(encryptPwd);
        if (seoTitle != null) article.setSeoTitle(seoTitle);
        if (seoKeywords != null) article.setSeoKeywords(seoKeywords);
        if (seoDescription != null) article.setSeoDescription(seoDescription);
        if (coverImage!=null) article.setCoverImage(coverImage);

        this.save(article);
        return ArticleAdminVo.toArticleAdminVo(article);
    }


    @Override
    public ArticleAdminVo editArticle(HttpServletRequest request, ArticleEditRequest articleEditRequest) {
        ThrowUtils.ThrowIf(articleEditRequest == null, ErrorCode.PARAMS_ERROR);
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        Article article = new Article();
        BeanUtils.copyProperties(articleEditRequest, article);
        article.setUserId(user.getId());
        //将Tags 转化成 List<TagsVo>
        Integer[] tags = articleEditRequest.getTags();
        List<TagsVo> tags1 = ArticleConstan.TAGS;
        List<TagsVo> filteredTags = tags1.stream().filter(tag-> Arrays.asList(tags).contains(tag.getId())).toList();
        article.setTags(JSONUtil.toJsonStr(filteredTags));
        this.updateById(article);
        return ArticleAdminVo.toArticleAdminVo(article);
    }

    @Override
    public QueryWrapper<Article> getQueryWrapper(ArticleQueryRequest articleQueryRequest) {
        Long id = articleQueryRequest.getId();
        String title = articleQueryRequest.getTitle();
        String content = articleQueryRequest.getContent();
        String summary = articleQueryRequest.getSummary();
        Long categoryId = articleQueryRequest.getCategoryId();
        String tags = articleQueryRequest.getTags();
        Integer status = articleQueryRequest.getStatus();
        Integer isTop = articleQueryRequest.getIsTop();
        Integer isHot = articleQueryRequest.getIsHot();
        Integer isComment = articleQueryRequest.getIsComment();
        Integer isEncrypt = articleQueryRequest.getIsEncrypt();
        String seoTitle = articleQueryRequest.getSeoTitle();
        String seoKeywords = articleQueryRequest.getSeoKeywords();
        String seoDescription = articleQueryRequest.getSeoDescription();
        String sortField = articleQueryRequest.getSortField();
        String sortOrder = articleQueryRequest.getSortOrder();

        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjUtil.isNotNull(id),"id",id);
        queryWrapper.eq(ObjUtil.isNotNull(categoryId),"categoryId",categoryId);
        queryWrapper.like(StrUtil.isNotBlank(title),"title",title);
        queryWrapper.like(StrUtil.isNotBlank(content),"content",content);
        queryWrapper.like(StrUtil.isNotBlank(summary),"summary",summary);
        queryWrapper.like(StrUtil.isNotBlank(tags),"tags",tags);
        queryWrapper.eq(ObjUtil.isNotNull(status),"status",status);
        queryWrapper.eq(ObjUtil.isNotNull(isTop),"isTop",isTop);
        queryWrapper.eq(ObjUtil.isNotNull(isHot),"isHot",isHot);
        queryWrapper.eq(ObjUtil.isNotNull(isComment),"isComment",isComment);
        queryWrapper.eq(ObjUtil.isNotNull(isEncrypt),"isEncrypt",isEncrypt);
        queryWrapper.like(StrUtil.isNotBlank(seoTitle),"seoTitle",seoTitle);
        queryWrapper.like(StrUtil.isNotBlank(seoKeywords),"seoKeywords",seoKeywords);
        queryWrapper.like(StrUtil.isNotBlank(seoDescription),"seoDescription",seoDescription);
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField),sortOrder.equals("ascend"),sortField);
        return queryWrapper;
    }

    @Override
    public List<ArticleAdminVo> getArticleAdminList(List<Article> articleList) {
        if(CollUtil.isEmpty(articleList)) return new ArrayList<>();
        return articleList.stream().map(ArticleAdminVo::toArticleAdminVo).collect(Collectors.toList());
    }

    @Override
    public Boolean deleteArticle(ArticleDeleteRequest articleDeleteRequest) {
        ThrowUtils.ThrowIf(articleDeleteRequest == null, ErrorCode.PARAMS_ERROR);
        boolean b = this.removeById(articleDeleteRequest.getArticleId());
        return b;
    }

    @Override
    public QueryWrapper<Article> getMyQueryWrapper(ArticleQueryRequest articleQueryRequest) {
        Long id = articleQueryRequest.getId();
        String title = articleQueryRequest.getTitle();
        String content = articleQueryRequest.getContent();
        String summary = articleQueryRequest.getSummary();
        Long categoryId = articleQueryRequest.getCategoryId();
        String tags = articleQueryRequest.getTags();
        Integer status = articleQueryRequest.getStatus();
        Integer isTop = articleQueryRequest.getIsTop();
        Integer isHot = articleQueryRequest.getIsHot();
        Integer isComment = articleQueryRequest.getIsComment();
        Integer isEncrypt = articleQueryRequest.getIsEncrypt();
        String seoTitle = articleQueryRequest.getSeoTitle();
        String seoKeywords = articleQueryRequest.getSeoKeywords();
        String seoDescription = articleQueryRequest.getSeoDescription();
        String sortField = articleQueryRequest.getSortField();
        String sortOrder = articleQueryRequest.getSortOrder();

        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(ObjUtil.isNotNull(id),"id",id);
        queryWrapper.eq(ObjUtil.isNotNull(categoryId),"categoryId",categoryId);
        queryWrapper.like(StrUtil.isNotBlank(title),"title",title);
        queryWrapper.like(StrUtil.isNotBlank(content),"content",content);
        queryWrapper.like(StrUtil.isNotBlank(summary),"summary",summary);
        queryWrapper.like(StrUtil.isNotBlank(tags),"tags",tags);
        queryWrapper.eq("status",1);
        queryWrapper.eq(ObjUtil.isNotNull(isTop),"isTop",isTop);
        queryWrapper.eq(ObjUtil.isNotNull(isHot),"isHot",isHot);
        queryWrapper.eq(ObjUtil.isNotNull(isComment),"isComment",isComment);
        queryWrapper.eq(ObjUtil.isNotNull(isEncrypt),"isEncrypt",isEncrypt);
        queryWrapper.like(StrUtil.isNotBlank(seoTitle),"seoTitle",seoTitle);
        queryWrapper.like(StrUtil.isNotBlank(seoKeywords),"seoKeywords",seoKeywords);
        queryWrapper.like(StrUtil.isNotBlank(seoDescription),"seoDescription",seoDescription);
        queryWrapper.orderBy(true,false,"isTop");
        queryWrapper.orderBy(StrUtil.isNotEmpty(sortField),sortOrder.equals("ascend"),sortField);
        return queryWrapper;
    }

    @Override
    public List<ArticleVo> getMyArticleList(List<Article> articleList) {
        if(articleList == null) return new ArrayList<>();
        return articleList.stream()
                        .map(article -> {
                            Integer isEncrypt = article.getIsEncrypt();
                            if(isEncrypt == 1){
                                article.setContent("该文章已加密！！！");
                            }else{
                                article.setContent(article.getContent().length()>=500?article.getContent().substring(0,500):article.getContent());
                            }
                            return article;
                        })
                        .map(ArticleVo::articleToVo)
                        .collect(Collectors.toList());
    }

    @Override
    public ArticleVo getArticle(HttpServletRequest request, ArticleDetailRequest articleDetailRequest) {
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", articleDetailRequest.getId());
        queryWrapper.eq("status",1);
        Article article = this.baseMapper.selectOne(queryWrapper);

        ThrowUtils.ThrowIf(article == null,ErrorCode.NOT_FOUND_ERROR,"文章不存在");
        if(article.getIsEncrypt() == 1){
            if(user != null && !Objects.equals(user.getUserRole(), UserConstan.ADMIN_ROLE)){
                article.setContent("");
            }else if(user == null){
                article.setContent("");
            }
        }
        return ArticleVo.articleToVo(article);
    }

    @Override
    public ArticleVo getArticleDetail(ArticleDetailPasswordRequest articleDetailPasswordRequest) {
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", articleDetailPasswordRequest.getArticleId());
        queryWrapper.eq("status",1);
        Article article = this.baseMapper.selectOne(queryWrapper);
        ThrowUtils.ThrowIf(article == null,ErrorCode.NOT_FOUND_ERROR,"文章不存在");
        ThrowUtils.ThrowIf(article.getIsEncrypt() != 1,ErrorCode.OPERATION_ERROR,"当前文章无需密码！");
        ThrowUtils.ThrowIf(!articleDetailPasswordRequest.getPassword().equals(article.getEncryptPwd()),
                ErrorCode.PARAMS_ERROR,"密码错误");
        return ArticleVo.articleToVo(article);
    }

    @Override
    public QueryWrapper<Article> getSearchQueryWrapper(ArticleSearchRequest articleSearchRequest) {
        QueryWrapper<Article> queryWrapper = new QueryWrapper<>();
        String searchContent = articleSearchRequest.getSearchContent();
        if (StrUtil.isNotBlank(searchContent)) {
            queryWrapper.and(w -> w
                    .like("title", searchContent)
                    .or()
                    .like("content", searchContent)
                    .or()
                    .like("summary", searchContent)
                    .or()
                    .like("tags", searchContent)
            );
        }
        return queryWrapper;

    }

    @Override
    public Boolean addBrowse(ArticleIdRequest articleIdRequest) {
        Article article = this.getById(articleIdRequest.getArticleId());
        ThrowUtils.ThrowIf(article == null,ErrorCode.NOT_FOUND_ERROR);
        article.setViewCount(article.getViewCount()+1);
        this.baseMapper.updateById(article);
        return true;
    }

    @Override
    public Blogimages UploadCover(HttpServletRequest request, MultipartFile file) throws IOException {
        Blogimages blogimages = blogimagesService.putImages(request, file, 2, "cover");
        return blogimages;
    }


    /**
     * 密码加密
     * @param password
     * @return
     */
    public String getEncryptPassword(String password) {
        final String SALT = "HAO_ARTICLE";
        return DigestUtil.md5Hex(password + SALT);
    }


}




