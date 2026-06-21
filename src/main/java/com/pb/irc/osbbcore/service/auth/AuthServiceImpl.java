package com.pb.irc.osbbcore.service.auth;

import com.pb.irc.osbbcore.dto.auth.AuthResponse;
import com.pb.irc.osbbcore.dto.auth.BankLoginRequest;
import com.pb.irc.osbbcore.dto.auth.WidgetInitDto;
import com.pb.irc.osbbcore.exception.NotImplementedException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;


@Service
// 🌟 Работать по умолчанию, ЕСЛИ свойства auth.mock нет или оно равно false
@ConditionalOnProperty(name = "auth.mock", havingValue = "false", matchIfMissing = true)
public class AuthServiceImpl implements AuthService {

    // 🌟 Магия Spring: значение "__Host-osbb-sid" само запишется в эту переменную при старте
    @Value("${auth.cookie.name:__Host-osbb-sid}")
    private String COOKIE_NAME;

    @Override
    public WidgetInitDto initWidget() {
        throw new NotImplementedException();
    }

    @Override
    public AuthResponse completeWidgetLogin(WidgetInitDto request) {
        throw new NotImplementedException();
    }

    @Override
    public AuthResponse bankLogin(BankLoginRequest request) {
        throw new NotImplementedException();
    }

    @Override
    public AuthResponse logout() {
        throw new NotImplementedException();
    }
}
