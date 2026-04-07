//package com.hao.hao_blog_backend.controller;
//
//import com.hao.hao_blog_backend.annotation.AuthCheck;
//import com.hao.hao_blog_backend.constan.UserConstan;
//import com.hao.hao_blog_backend.execption.BusinessException;
//import com.hao.hao_blog_backend.execption.ErrorCode;
//import com.hao.hao_blog_backend.manager.CosManager;
//import com.hao.hao_blog_backend.response.BaseResponse;
//import com.hao.hao_blog_backend.response.ResultUtils;
//import jakarta.annotation.Resource;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.web.bind.annotation.*;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.io.File;
//
//@RestController
//@RequestMapping("/")
//@Slf4j
//public class HealthController {
//
//    @Resource
//    CosManager cosManager;
//
//    @GetMapping("/health")
//    public BaseResponse<String> health(){
//        return ResultUtils.success("ok");
//    }
//
//    /**
//     * 测试文件上传
//     *
//     * @param multipartFile
//     * @return
//     */
//    @AuthCheck(mustRole = UserConstan.ADMIN_ROLE)
//    @PostMapping("/test/upload")
//    public BaseResponse<String> testUploadFile(@RequestPart("file") MultipartFile multipartFile) {
//        // 文件目录
//        String filename = multipartFile.getOriginalFilename();
//        String filepath = String.format("/test/%s", filename);
//        File file = null;
//        try {
//            // 上传文件
//            file = File.createTempFile(filepath, null);
//            multipartFile.transferTo(file);
//            cosManager.putObject(filepath, file);
//            // 返回可访问地址
//            return ResultUtils.success(filepath);
//        } catch (Exception e) {
//            log.error("file upload error, filepath = " + filepath, e);
//            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "上传失败");
//        } finally {
//            if (file != null) {
//                // 删除临时文件
//                boolean delete = file.delete();
//                if (!delete) {
//                    log.error("file delete error, filepath = {}", filepath);
//                }
//            }
//        }
//    }
//
//}
