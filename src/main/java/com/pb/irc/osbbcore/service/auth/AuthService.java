package com.pb.irc.osbbcore.service.auth;

import com.pb.irc.osbbcore.dto.auth.AuthResponse;
import com.pb.irc.osbbcore.dto.auth.BankLoginRequest;
import com.pb.irc.osbbcore.dto.auth.WidgetInitDto;

public interface AuthService {
    // 1. POST /auth/widget-init
    WidgetInitDto initWidget();

    // 2. POST /auth/complete-widget-login
    AuthResponse completeWidgetLogin(WidgetInitDto request);

    // 3. POST /auth/bank-login
    AuthResponse bankLogin(BankLoginRequest request);

    // 4. POST /auth/logout
    AuthResponse logout();
}
