package com.pb.irc.osbbcore.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Деталі помилки валідації конкретного рядка в Excel файлі")
public class ExcelRowValidationError {

    @NotNull
    @Schema(description = "Номер рядка в Excel (починаючи з 1)", example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("row_number")
    private Integer rowNumber;

    @Schema(description = "Назва колонки, в якій знайдено помилку", example = "Номер телефону")
    @JsonProperty("column_name")
    private String columnName;

    @NotNull
    @Schema(description = "Текст помилки для відображення", example = "Некоректний формат номера телефону", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("error_message")
    private String errorMessage;
}