package com.pb.irc.osbbcore.controller.rest;

import com.pb.irc.osbbcore.dto.auth.AuthResponse;
import com.pb.irc.osbbcore.dto.auth.BankLoginRequest;
import com.pb.irc.osbbcore.dto.auth.WidgetInitDto;
import com.pb.irc.osbbcore.service.auth.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Ендпоінти для автентифікації користувачів через ПриватБанк")
public class AuthController {

    private final AuthService authService;

    // Внедряем сервис через конструктор (лучшая практика Spring)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/widget-init")
    @Operation(summary = "Ініціалізація віджета", description = "Генерує початковий токен сесії для віджета Привату")
    public ResponseEntity<WidgetInitDto> initWidget() {
        WidgetInitDto response = authService.initWidget();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/complete-widget-login")
    @Operation(summary = "Завершення логіну через віджет", description = "Приймає токен віджета та створює повноцінну сесію користувача")
    public ResponseEntity<AuthResponse> completeWidgetLogin(@Valid @RequestBody WidgetInitDto request) {
        AuthResponse response = authService.completeWidgetLogin(request);

        return toResponseEntity(response);
    }

    @PostMapping("/bank-login")
    @Operation(summary = "Вхід через банківську систему (SSO)", description = "Автентифікація за допомогою прямого SSO токена Приват24")
    public ResponseEntity<AuthResponse> bankLogin(@Valid @RequestBody BankLoginRequest request) {
        AuthResponse response = authService.bankLogin(request);

        return toResponseEntity(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "Вихід із системи", description = "Анулює поточну сесію користувача")
    @ApiResponse(
            responseCode = "200",
            description = "Успішний вихід із системи",
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "Успішний вихід",
                            value = "{\"status\": \"LOGGED_OUT\"}" // 🌟 Явно задаем правильный пример в формате JSON
                    )
            )
    )
    public ResponseEntity<AuthResponse> logout() {
        AuthResponse response = authService.logout();

        return toResponseEntity(response);
    }

    // 🌟 Вот он — наш универсальный хелпер-метод, который убрал весь дубляж:
    private ResponseEntity<AuthResponse> toResponseEntity(AuthResponse response) {
        if (response != null && response.getCookie() != null) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, response.getCookie().toString())
                    .body(response);
        }
        return ResponseEntity.ok(response);
    }
}
