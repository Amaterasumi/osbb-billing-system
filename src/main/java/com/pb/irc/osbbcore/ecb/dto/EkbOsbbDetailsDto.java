package com.pb.irc.osbbcore.ecb.dto;

import java.util.List;

// 3. Основной объект информации об ОСББ из ЕКБ
public record EkbOsbbDetailsDto(
        int ekbId,
        String name,
        String edrpou,          // ОКПО
        EkbAddressDto address,
        List<EkbRelatedPersonDto> relatedPersons
) {}
