package com.pb.irc.osbbcore.service;

import com.pb.irc.osbbcore.dto.UserSessionDto;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    public UserSessionDto validateAndGetSession(String token) {
        // 🌟 TDD-заглушка: если токен есть, притворяемся, что он валидный
        // и привязан к пользователю "user-777" и ОСББ "osbb-111"
        if (token != null && !token.isBlank()) {
            return new UserSessionDto("user-777", "osbb-111");
        }
        return null; // Сессия невалидна
    }
}
