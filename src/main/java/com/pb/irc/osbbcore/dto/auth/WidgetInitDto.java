package com.pb.irc.osbbcore.dto.auth;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * WidgetInitResponse
 */
@Data                  // Автоматически создаст геттеры, сеттеры, toString, equals, hashCode
@NoArgsConstructor     // Пустой конструктор (нужен для Jackson)
@AllArgsConstructor    // Конструктор со всеми полями
public class WidgetInitDto {

    /**
     * Згенерований токен сесії віджета Привату
     * @return widgetToken
     */
    @NotNull
    @Schema(name = "widget_token",
            example = "conv_ext0936c76a4750819fe6fd9b1892237132c21466f016dEoJwUVy",
            description = "Згенерований токен сесії віджета Привату",
            requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("widget_token")
    private String widgetToken;
}

