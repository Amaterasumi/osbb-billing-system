package com.pb.irc.osbbcore.dto.error;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Універсальний об'єкт відповіді у разі виникнення помилки в системі.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Універсальний об'єкт відповіді при виникненні помилки")
public class ErrorResponse {

    @NotNull
    @Schema(
            name = "error_group",
            example = "VALIDATION_ERROR",
            description = "Верхньорівнева група помилки для визначення логіки поведінки фронтенду.",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("error_group")
    private ErrorGroupEnum errorGroup;

    @NotNull
    @Schema(
            name = "error_code",
            example = "INVALID_PHONE_FORMAT",
            description = "Унікальний стійкий код конкретної помилки. Використовується фронтендом як КЛЮЧ для локалізації.",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("error_code")
    private String errorCode;

    @NotNull
    @Schema(
            name = "message",
            example = "Field 'phone' must match pattern +380XXXXXXXXX.",
            description = "Технічний опис помилки мовою розробника. Призначений виключно для логування та дебагу.",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("message")
    private String message;

}