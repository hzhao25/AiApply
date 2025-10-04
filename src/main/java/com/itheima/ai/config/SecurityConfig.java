package com.itheima.ai.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. 关闭 CSRF 保护 (对于API开发通常是必要的)
                .csrf(csrf -> csrf.disable())

                // 3. 配置 URL 访问权限
                .authorizeHttpRequests(authorize -> authorize
                        // 关键配置：允许所有请求通过，无需认证
                        .anyRequest().permitAll()
                );

        return http.build();
    }
}
