package com.pb.irc.osbbcore.dto.error;

import lombok.Getter;

@Getter
public enum ErrorCode {

    // Ошибки авторизации
    UNAUTHORIZED("Помилка авторизації: відсутня сесійна кука __Host-osbb-sid."),
    INVALID_SESSION("Сесія недійсна або застаріла."),
    FORBIDDEN("Доступ заборонено: у вас немає прав доступу до цього ОСББ."),

    // Системные ошибки
    METHOD_NOT_IMPLEMENTED("Метод ще не реалізований — піди допиши його!"),
    INTERNAL_SYSTEM_ERROR("Проізошла внутрішня помилка системи: "),

    // Ошибки бизнес-логики Excel (из прошлых шагов)
    EXCEL_VALIDATION_FAILED("Файл містить помилки у рядках.");

    // Оставляем только одно поле — для текста!
    private final String message;

    ErrorCode(String message) {
        this.message = message;
    }

    // 🌟 Хелпер-метод, чтобы было красиво вызывать .getCode() вместо .name()
    public String getCode() {
        return this.name();
    }
}