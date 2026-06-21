package com.pb.irc.osbbcore.dto.files;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor // 🌟 Обязательно для Swagger/Jackson
@EqualsAndHashCode(callSuper = true) // 🌟 Включает поле status в проверки equals/hashCode
@ToString(callSuper = true)          // 🌟 Включает поле status в вывод toString
public class ImportResidentsResponseDto extends BaseResponseDto {

    private Meta meta;

    // Конструктор, который принимает мета-данные и автоматически ставит статус SUCCESS
    public ImportResidentsResponseDto(Meta meta) {
        super(ResponseStatusEnum.SUCCESS);
        this.meta = meta;
    }

    @Data
    @NoArgsConstructor  // 🌟 Обязательно тут
    @AllArgsConstructor
    public static class Meta {
        @JsonProperty("osbb_id")
        private String osbbId;
        @JsonProperty("file_name")
        private String fileName;
        @JsonProperty("total_rows_processed")
        private int totalRowsProcessed;
        @JsonProperty("inserted_apartments")
        private int insertedApartments;
        @JsonProperty("inserted_residents")
        private int insertedResidents;
        @JsonProperty("total_saldo_imported")
        private BigDecimal totalSaldoImported;
    }
}
