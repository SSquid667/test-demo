package com.xingqiu.Configuration;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置
 *
 * 允许的源从 app.cors.allowed-origins 读，dev / prod 各自在 yml 里配，
 * 不再把 localhost:8000 写死在代码里。
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /** 多个源用逗号分隔；为空表示不开跨域（前后端同域部署时走这条） */
    @Value("${app.cors.allowed-origins:}")
    private String allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        if (StringUtils.isBlank(allowedOrigins)) {
            return;
        }
        String[] origins = allowedOrigins.split(",");
        for (int i = 0; i < origins.length; i++) {
            origins[i] = origins[i].trim();
        }
        registry.addMapping("/**")
                .allowedOrigins(origins)     // 不能写 *，否则和 allowCredentials 冲突
                .allowCredentials(true)       // 允许浏览器带 Cookie
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .maxAge(3600);
    }
}
