package com.campus.forum.config;

import com.campus.forum.service.FileService;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 静态资源映射：将 /uploads/** 映射到本地上传目录
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final FileService fileService;

    public WebConfig(FileService fileService) {
        this.fileService = fileService;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String dir = fileService.getUploadDir().replace('\\', '/');
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + dir + "/");
    }
}
