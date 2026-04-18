package com.hao.hao_blog_backend.service.impl;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.manager.FileManager;
import com.hao.hao_blog_backend.mapper.BlogimagesMapper;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.domain.User;
import com.hao.hao_blog_backend.model.dto.file.UploadPictureResult;
import com.hao.hao_blog_backend.service.BlogimagesService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
* @author haogu
* @description 针对表【blogimages(博客图片资源表（驼峰）)】的数据库操作Service实现
* @createDate 2026-04-03 00:12:45
*/
@Service
public class BlogimagesServiceImpl extends ServiceImpl<BlogimagesMapper, Blogimages>
    implements BlogimagesService {

    @Resource
    FileManager fileManager;

    @Override
    public Blogimages putImages(HttpServletRequest request,MultipartFile multipartFile,Integer sourceType) {
        //查找用户
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        UploadPictureResult uploadPictureResult = fileManager.uploadPicture(multipartFile, String.format("%s/%s/%s", "public", "person", user.getId()));
        return saveFile(multipartFile,sourceType,uploadPictureResult,user);
    }

    @Override
    public Blogimages putImages(HttpServletRequest request, MultipartFile multipartFile, Integer sourceType, String prefix) {
        //查找用户
        User user = (User)request.getSession().getAttribute(UserConstan.USER_LOGIN_STATE);
        ThrowUtils.ThrowIf(user == null, ErrorCode.NOT_L0GIN_ERROR);
        String filePath = String.format("%s/%s/%s", "public", prefix, user.getId());
        UploadPictureResult uploadPictureResult;
        if(sourceType == 4)
            uploadPictureResult= fileManager.uploadPicture(multipartFile, filePath,2);
        else{
            uploadPictureResult= fileManager.uploadPicture(multipartFile, filePath);
        }
        return saveFile(multipartFile,sourceType,uploadPictureResult,user);
    }

    public Blogimages saveFile(MultipartFile multipartFile,Integer sourceType,UploadPictureResult uploadPictureResult,User user) {
        if(uploadPictureResult == null)
            return null;
        Blogimages blogimages = new Blogimages();
        blogimages.setImageName(multipartFile.getOriginalFilename());
        blogimages.setSaveName(uploadPictureResult.getPicName());
        blogimages.setFilePath(uploadPictureResult.getUrl());
        blogimages.setFileSize(uploadPictureResult.getPicSize());
        blogimages.setFileExt(FileUtil.getSuffix(multipartFile.getOriginalFilename()));
        blogimages.setWidth(uploadPictureResult.getPicWidth());
        blogimages.setHeight(uploadPictureResult.getPicHeight());
        if(ObjectUtil.isNotNull(sourceType))blogimages.setSourceType(sourceType);
        blogimages.setSourceId(user.getId());
        boolean b = this.saveOrUpdate(blogimages);
        ThrowUtils.ThrowIf(!b, ErrorCode.OPERATION_ERROR,"媒体上传失败");
        return blogimages;
    }
}




