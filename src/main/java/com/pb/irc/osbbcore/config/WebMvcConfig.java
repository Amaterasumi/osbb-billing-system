package com.pb.irc.osbbcore.config;

import com.pb.irc.osbbcore.config.security.SecurityInterceptor;
import com.pb.irc.osbbcore.config.security.UserSessionArgumentResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final SecurityInterceptor securityInterceptor;
    private final UserSessionArgumentResolver userSessionArgumentResolver; // 🌟 Внедряем резолвер

    public WebMvcConfig(SecurityInterceptor securityInterceptor,
                        UserSessionArgumentResolver userSessionArgumentResolver) {
        this.securityInterceptor = securityInterceptor;
        this.userSessionArgumentResolver = userSessionArgumentResolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(securityInterceptor)
                .addPathPatterns("/**") // 🔒 Защищаем ВСЁ абсолютно
                .excludePathPatterns(
                        "/api/v1/auth/**",           // 🔓 Открыто: логин/выход
                        "/v3/api-docs",              // 🔓 Открыто: сам JSON документации
                        "/v3/api-docs/**",           // 🔓 Открыто: подпапки документации
                        "/swagger-ui/**",            // 🔓 Открыто: интерфейс Swagger
                        "/swagger-ui.html",          // 🔓 Открыто: старая ссылка Swagger
                        "/favicon.ico",               // 🔓 Открыто: иконка сайта в браузере
                        "/graphql/**",
                        "/graphiql/**"
                );
    }

    // 🌟 Регистрируем резолвер аргументов
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(userSessionArgumentResolver);
    }
}
