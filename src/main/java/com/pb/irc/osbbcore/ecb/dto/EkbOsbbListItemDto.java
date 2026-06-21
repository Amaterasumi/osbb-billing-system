package com.pb.irc.osbbcore.ecb.dto;

// 4. Легкий объект для краткого списка ОСББ
public record EkbOsbbListItemDto(
        int ekbId,
        String name,
        String edrpou,
        String fullAddress
) {}
