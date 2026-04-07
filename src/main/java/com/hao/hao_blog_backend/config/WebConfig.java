package com.hao.hao_blog_backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${avatar.upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 访问路径：/avatar/xxx.jpg
        // 映射到本地路径：file:D:/data/avatar/
        registry.addResourceHandler("/avatar/**")
                .addResourceLocations("file:" + uploadPath);
    }
}