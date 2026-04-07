package com.hao.hao_blog_backend.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.multipart.MultipartFile;

/**
* @author haogu
* @description 针对表【blogimages(博客图片资源表（驼峰）)】的数据库操作Service
* @createDate 2026-04-03 00:12:46
*/
public interface BlogimagesService extends IService<Blogimages> {
    Blogimages putImages(HttpServletRequest request, MultipartFile multipartFile,Integer sourceType);

    Blogimages putImages(HttpServletRequest request, MultipartFile multipartFile, Integer sourceType, String prefix);
}
