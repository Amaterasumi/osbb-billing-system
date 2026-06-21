package com.pb.irc.osbbcore.dto.files;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseResponseDto {
    // По умолчанию всегда ставим SUCCESS для успешных ответов
    private ResponseStatusEnum status = ResponseStatusEnum.SUCCESS;
}
