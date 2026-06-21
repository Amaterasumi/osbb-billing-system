package com.pb.irc.osbbcore.ecb.dto;

// 2. Структура адреса внутри ЕКБ
public record EkbAddressDto(
        int cityTypeCode,       // Например, 1 - город, 2 - село
        String cityName,
        int streetTypeCode,     // Например, 1 - улица, 2 - проспект
        String streetName,
        String houseNumber,
        String fullAddress
) {}
