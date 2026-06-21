package com.pb.irc.osbbcore.config.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pb.irc.osbbcore.dto.error.ErrorCode;
import com.pb.irc.osbbcore.dto.error.ErrorGroupEnum;
import com.pb.irc.osbbcore.dto.error.ErrorResponse;
import com.pb.irc.osbbcore.service.SessionService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Optional;

@Component
public class SecurityInterceptor implements HandlerInterceptor {

    @Value("${auth.cookie.name:__Host-osbb-sid}")
    private String COOKIE_NAME;

    private final SessionService sessionService;
    private final ObjectMapper objectMapper; // 🌟 Спринг сам даст нам готовый Jackson

    // Внедряем зависимости через конструктор
    public SecurityInterceptor(SessionService sessionService, ObjectMapper objectMapper) {
        this.sessionService = sessionService;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

// 🧼 Находим токен, валидируем сессию и сохраняем её в один поток без единого if!
        Optional.ofNullable(request.getCookies())
                .stream()
                .flatMap(Arrays::stream)
                .filter(cookie -> COOKIE_NAME.equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst()
                // Если токен нашли, передаем его в сервис сессий
                .map(sessionService::validateAndGetSession)
                // Если сессия валидна, сохраняем её в атрибуты запроса
                .ifPresent(session -> request.setAttribute(SecurityConstants.CURRENT_USER_SESSION_ATTR, session));

// Если атрибут успешно записался — значит всё ок, пускаем дальше
        if (request.getAttribute(SecurityConstants.CURRENT_USER_SESSION_ATTR) != null) {
            return true;
        }

        // 3. Красивый цивилизованный возврат JSON ошибки через Jackson, если куки нет или она тухлая
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType("application/json;charset=UTF-8");

        // Создаем наш стандартный объект ошибки
        ErrorResponse errorResponse = new ErrorResponse(
                ErrorGroupEnum.AUTH_ERROR,
                ErrorCode.UNAUTHORIZED.getCode(),
                ErrorCode.UNAUTHORIZED.getMessage()
        );

        // 🧼 Магия: Jackson сам превращает объект в идеальную JSON-строку
        String jsonError = objectMapper.writeValueAsString(errorResponse);
        response.getWriter().write(jsonError);

        return false; // 🔒 Блокируем запрос
    }
}
