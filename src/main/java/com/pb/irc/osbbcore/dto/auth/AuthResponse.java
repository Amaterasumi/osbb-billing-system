package com.pb.irc.osbbcore.dto.auth;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.ResponseCookie;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Універсальна відповідь про статус сесії користувача")
public class AuthResponse {

    @Schema(
            description = "Поточний статус сесії",
            example = "AUTHORIZED",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("status")
    private AuthStatusEnum status; // Наш общий энам, который мы сделали на прошлом шаге

    @JsonIgnore // Фронтенд этого поля в JSON не увидит!
    private ResponseCookie cookie; // Здесь сервис оставит куку для контроллера
}

