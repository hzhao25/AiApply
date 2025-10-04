package com.itheima.ai.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

//解决浏览器跨域访问限制
//实现 WebMvcConfigurer 接口并重写 addCorsMappings 方法，来配置 Spring MVC 的 CORS 策略
@Configuration
public class MvcConfiguration implements WebMvcConfigurer {


    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")//对所有url路径应用这个cors配置
                .allowedOrigins("*")//允许所有来源访问
                .allowedMethods("GET","POST","PUT","DELETE","OPTIONS")//允许的http方法
                .allowedHeaders("*");//允许所有请求头
    }
}
