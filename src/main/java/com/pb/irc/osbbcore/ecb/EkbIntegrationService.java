package com.pb.irc.osbbcore.ecb;

import com.pb.irc.osbbcore.ecb.dto.EkbOsbbDetailsDto;
import com.pb.irc.osbbcore.ecb.dto.EkbOsbbListItemDto;

import java.util.List;

public interface EkbIntegrationService {

    /**
     * 1) Получение списка ОСББ по ИД-пользователя.
     */
    List<EkbOsbbListItemDto> getOsbbListByUserId(String userId);

    /**
     * 2) Получение детальной информации по ИД-ЕКБ ОСББ с проверкой доступа для пользователя.
     */
    EkbOsbbDetailsDto getOsbbDetailsWithAccessCheck(int ekbId, String userId);
}
