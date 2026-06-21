package com.pb.irc.osbbcore.ecb.dto;

import java.util.List;

// 1. Связанное лицо с полномочиями
public record EkbRelatedPersonDto(
        String fullName,
        String taxId,           // ИНН
        String role,            // Председатель, Бухгалтер, Член правления
        List<String> permissions // Список полномочий (подпись документов, просмотр счетов и т.д.)
) {}
