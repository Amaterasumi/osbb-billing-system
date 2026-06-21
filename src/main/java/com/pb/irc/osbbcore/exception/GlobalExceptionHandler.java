package com.pb.irc.osbbcore.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pb.irc.osbbcore.dto.error.ErrorCode;
import com.pb.irc.osbbcore.dto.error.ErrorGroupEnum;
import com.pb.irc.osbbcore.dto.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

@Slf4j // 🌟 Добавляем логгер сюда
@ControllerAdvice // 🌟 Говорит Спрингу: "Я слежу за всеми ошибками в приложении!"
public class GlobalExceptionHandler {

    // 🌟 Внедряем ObjectMapper через конструктор
    private final ObjectMapper objectMapper;

    public GlobalExceptionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    // 🎯 Этот метод поймает именно наш NotImplementedException
    @ExceptionHandler(NotImplementedException.class)
    public ResponseEntity<ErrorResponse> handleNotImplemented(NotImplementedException ex) {

        ErrorResponse errorResponse = new ErrorResponse(
                ErrorGroupEnum.SYSTEM_ERROR, // Группа из нашего энама
                ex.getErrorCode(),                        // Код ("METHOD_NOT_IMPLEMENTED")
                ex.getMessage()                           // Текст подсказки для разработчика
        );

        // Возвращаем статус 501 Not Implemented и наш красивый JSON
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).body(errorResponse);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {

        ErrorResponse errorResponse = new ErrorResponse(
                ErrorGroupEnum.SYSTEM_ERROR,
                ex.getErrorCode(),
                ex.getMessage()
        );

        // Возвращаем статус 501 Not Implemented и наш красивый JSON
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
    }

    // 🛡️ Бонус: улавливатель для вообще всех остальных непредвиденных ошибок (на всякий случай)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleAllUncaughtExceptions(Exception ex, WebRequest request) {

        // 1. Извлекаем нативный HttpServletRequest, чтобы достать метод и путь
        HttpServletRequest nativeRequest = ((ServletWebRequest) request).getRequest();
        String httpMethod = nativeRequest.getMethod(); // POST, GET и т.д.
        String requestUri = nativeRequest.getRequestURI(); // /api/v1/...

        // 2. Собираем Query-параметры запроса (если они были), чтобы понимать, с какими данными пришел фронт
        String queryParams = nativeRequest.getParameterMap().entrySet().stream()
                .map(entry -> entry.getKey() + "=" + String.join(",", entry.getValue()))
                .collect(Collectors.joining("&"));

        String fullPath = queryParams.isEmpty() ? requestUri : requestUri + "?" + queryParams;

        // 🌟 2. БЕЗОПАСНО ДОСТАЕМ СЫРОЙ ВХОДЯЩИЙ JSON ИЗ КЭША ЗАПРОСА
        String incomingJson = "{}";
        if (nativeRequest instanceof ContentCachingRequestWrapper wrapper) {
            byte[] buf = wrapper.getContentAsByteArray();
            if (buf.length > 0) {
                incomingJson = new String(buf, 0, buf.length, StandardCharsets.UTF_8);
            }
        } else {
            // Если Spring еще не успел обернуть запрос, пробуем аккуратно подсмотреть параметры формы
            incomingJson = "[Форма/Multipart або сирий потік не збуферизовано]";
        }

        ErrorResponse errorResponse = new ErrorResponse(
                ErrorGroupEnum.SYSTEM_ERROR,
                ErrorCode.INTERNAL_SYSTEM_ERROR.getCode(),
                ErrorCode.INTERNAL_SYSTEM_ERROR.getMessage() + ex.getMessage()
        );

        // 🌟 ПРЕВРАЩАЕМ ОШИБКУ В КРАСИВЫЙ JSON (Pretty Print)
        String jsonErrorResponse = "{}";
        try {
            jsonErrorResponse = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(errorResponse);
        } catch (Exception e) {
            jsonErrorResponse = errorResponse.toString(); // Страховка
        }

// 📝 5. ЛОГИРУЕМ ВСЁ: Путь, Входящий JSON (который сломал систему), ошибку и ответ
        log.error("💥 [GLOBAL ERROR] Сбій обробки запиту! \n" +
                        "👉 ПУТЬ ЗАПРОСА: {} {} \n" +
                        "📥 ВХОДЯЩИЙ JSON ОТ ФРОНТА:\n{} \n" +
                        "❌ ОШИБКА СИСТЕМЫ: {} \n" +
                        "👈 ОТВЕТ ФРОНТЕНДУ (JSON):\n{}",
                httpMethod, fullPath, incomingJson, ex.getMessage(), jsonErrorResponse, ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}