package com.pb.irc.osbbcore.dto.error;

import io.swagger.v3.oas.annotations.media.Schema;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.util.List;

@Data
@NoArgsConstructor
// 🌟 Эти две аннотации заставляют Lombok учитывать поля родительского ErrorResponse:
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Schema(description = "Об'єкт відповіді при невдалій валідації Excel-файлу (з делізацією по рядках)")
public class ExcelValidationResponse extends ErrorResponse {

    @NotNull
    @Schema(description = "Список деталізованих помилок по кожному рядку файлу", requiredMode = Schema.RequiredMode.REQUIRED)
    @JsonProperty("row_errors")
    private List<ExcelRowValidationError> rowErrors;

    // Конструктор для удобного создания объекта
    public ExcelValidationResponse(ErrorGroupEnum errorGroup, String errorCode, String message, List<ExcelRowValidationError> rowErrors) {
        super(errorGroup, errorCode, message); // Передаем общие поля в родительский класс
        this.rowErrors = rowErrors;
    }
}
