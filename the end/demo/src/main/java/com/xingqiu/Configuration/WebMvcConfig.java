package com.xingqiu.Configuration;

import com.xingqiu.interceptor.AuthInterceptor;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * Web MVC 配置：注册鉴权拦截器 + 头像静态资源映射
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private AuthInterceptor authInterceptor;

    /** 头像保存目录，和上传接口用同一个配置 */
    @Value("${app.upload.avatar-dir:./uploads/avatar}")
    private String avatarDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 全路径注册，具体是否鉴权由方法上的 @AuthCheck 决定
        registry.addInterceptor(authInterceptor).addPathPatterns("/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 磁盘上的头像通过 /api/upload/avatar/xxx.jpg 直接访问（context-path 会自动带上）
        String dir = Paths.get(avatarDir).toAbsolutePath().normalize().toString();
        registry.addResourceHandler("/upload/avatar/**")
                .addResourceLocations("file:" + dir + "/");
    }
}
