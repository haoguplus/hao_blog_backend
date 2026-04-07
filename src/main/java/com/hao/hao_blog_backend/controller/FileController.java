package com.hao.hao_blog_backend.controller;

import com.hao.hao_blog_backend.annotation.AuthCheck;
import com.hao.hao_blog_backend.constan.UserConstan;
import com.hao.hao_blog_backend.execption.ErrorCode;
import com.hao.hao_blog_backend.execption.ThrowUtils;
import com.hao.hao_blog_backend.model.domain.Blogimages;
import com.hao.hao_blog_backend.model.dto.file.UploadPictureRequest;
import com.hao.hao_blog_backend.response.BaseResponse;
import com.hao.hao_blog_backend.response.ResultUtils;
import com.hao.hao_blog_backend.service.BlogimagesService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/file")
public class FileController {
   @Resource
   BlogimagesService blogimagesService;

   @PostMapping("/uploadImg")
   @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
   public BaseResponse<Blogimages> pushImage(HttpServletRequest request, @RequestPart("file") MultipartFile file,UploadPictureRequest uploadPictureRequest){
       ThrowUtils.ThrowIf(file == null || uploadPictureRequest == null, ErrorCode.PARAMS_ERROR);
       Blogimages blogimages = blogimagesService.putImages(request, file, uploadPictureRequest.getSourceType());
       return ResultUtils.success(blogimages);
   }
}
