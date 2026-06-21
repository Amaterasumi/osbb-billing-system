package com.pb.irc.osbbcore.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Запит на автентифікацію через SSO токен ПриватБанку")
public class BankLoginRequest {

    @NotNull
    @Schema(
            description = "Одноразовий токен сесії SSO",
            example = "99fa78bc661d4a90f882b",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("sso_token")
    private String ssoToken; // В Java используем camelCase

    @NotNull
    @Schema(
            description = "Джерело запиту (платформа банківської системи)",
            example = "PRIVAT24_WEB",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    @JsonProperty("bank_system_source")
    private BankSystemSource bankSystemSource;
}

