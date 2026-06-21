package com.pb.irc.osbbcore.service.auth;

import com.pb.irc.osbbcore.dto.auth.AuthResponse;
import com.pb.irc.osbbcore.dto.auth.AuthStatusEnum;
import com.pb.irc.osbbcore.dto.auth.BankLoginRequest;
import com.pb.irc.osbbcore.dto.auth.WidgetInitDto;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value; // 🌟 Важно импортировать именно этот класс

@Service
// 🌟 Магия одной галочки: этот сервис активируется, только если auth.mock=true
@ConditionalOnProperty(name = "auth.mock", havingValue = "true")
public class AuthServiceMockImpl implements AuthService {

    // 🌟 Магия Spring: значение "__Host-osbb-sid" само запишется в эту переменную при старте
    @Value("${auth.cookie.name:__Host-osbb-sid}")
    private String COOKIE_NAME;

    @Override
    public WidgetInitDto initWidget() {
        // Мокаем токен виджета, возвращаем заглушку сразу
        return new WidgetInitDto("MOCK_WIDGET_TOKEN_12345");
    }

    @Override
    public AuthResponse completeWidgetLogin(WidgetInitDto request) {
        // Создаем правильную Spring-куку прямо в сервисе
        ResponseCookie mockCookie = ResponseCookie.from(COOKIE_NAME, "MOCK_SESSION")
                .path("/")
                .httpOnly(true)
                .maxAge(86400)
                .build();
        // Кто бы что ни прислал — мы авторизованы!
        return new AuthResponse(AuthStatusEnum.AUTHORIZED, mockCookie);
    }

    @Override
    public AuthResponse bankLogin(BankLoginRequest request) {
        // Прямой вход через банк тоже сразу пускает
        return completeWidgetLogin(null);
    }

    @Override
    public AuthResponse logout() {
        // Кука на удаление (maxAge = 0)
        ResponseCookie deleteCookie = ResponseCookie.from(COOKIE_NAME, "")
                .path("/")
                .httpOnly(true)
                .maxAge(0)
                .build();

        return new AuthResponse(AuthStatusEnum.LOGGED_OUT, deleteCookie);
    }
}