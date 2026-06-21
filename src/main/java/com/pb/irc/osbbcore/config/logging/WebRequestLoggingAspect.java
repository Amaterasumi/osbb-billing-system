package com.pb.irc.osbbcore.config.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
@Slf4j
public class WebRequestLoggingAspect {

    // 🌟 Внедряем ObjectMapper для превращения DTO в настоящий JSON
    private final ObjectMapper objectMapper;

    public WebRequestLoggingAspect(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Pointcut("@within(org.springframework.web.bind.annotation.RestController)")
    public void restControllerMethods() {}

    @Around("restControllerMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        String uri = "UNKNOWN";
        String httpMethod = "UNKNOWN";

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            uri = request.getRequestURI();
            httpMethod = request.getMethod();
        }

        String className = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        // 🌟 УМНАЯ СЕРИАЛИЗАЦИЯ ВХОДЯЩИХ ПАРАМЕТРОВ В JSON
        StringBuilder jsonArgs = new StringBuilder();
        Object[] methodArgs = joinPoint.getArgs();

        if (methodArgs != null && methodArgs.length > 0) {
            for (Object arg : methodArgs) {
                if (arg == null) continue;

                String argClassName = arg.getClass().getName();
                // 🛡️ Пропускаем стандартные системные классы сервлетов и Спринга, чтобы Jackson не ломался
                if (argClassName.startsWith("jakarta.servlet") ||
                        argClassName.startsWith("org.springframework") ||
                        argClassName.contains("UserSessionDto")) { // Скрытую сессию тоже не светим в JSON
                    continue;
                }

                try {
                    // Превращаем входящий DTO в красивый JSON
                    String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(arg);
                    jsonArgs.append("\n").append(json);
                } catch (Exception e) {
                    // Если вдруг это какой-то простой тип (String, Long) или файл, пишем как есть
                    jsonArgs.append("\n [Простий тип або файл]: ").append(arg);
                }
            }
        }

        // Если параметров от фронта не было (например, пустой GET-запрос)
        String finalParams = jsonArgs.length() > 0 ? jsonArgs.toString() : " {}";

        // 🚀 Логируем старт запроса с НАСТОЯЩИМ JSON от фронтенда
        log.info("🚀 [API START] {} {} | Метод: {}.{}() | \n👉 ЗАПРОС ОТ ФРОНТЕНДА (JSON):{}",
                httpMethod, uri, className, methodName, finalParams);

        long startTime = System.currentTimeMillis();

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable throwable) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("💥 [API ERROR] {} {} | Збій у {}.{}() за {} ms | Помилка: {}",
                    httpMethod, uri, className, methodName, executionTime, throwable.getMessage());
            throw throwable;
        }

        long executionTime = System.currentTimeMillis() - startTime;

        // 🌟 ПРЕВРАЩАЕМ ОТВЕТ В JSON С ПЕРЕНОСАМИ СТРОК (PRETTY PRINT)
        String jsonResponse = "{}";
        try {
            if (result instanceof ResponseEntity<?> responseEntity) {
                if (responseEntity.getBody() != null) {
                    // Сериализуем внутренний DTO в красивую JSON-строку
                    jsonResponse = objectMapper.writerWithDefaultPrettyPrinter()
                            .writeValueAsString(responseEntity.getBody());
                }
            } else if (result != null) {
                jsonResponse = objectMapper.writerWithDefaultPrettyPrinter()
                        .writeValueAsString(result);
            }
        } catch (Exception e) {
            // Страховка: если Jackson вдруг не сможет распарсить объект (например, бинарный файл/экспорт Excel)
            jsonResponse = "[Не вдалося серіалізувати об'єкт у JSON или это byte[]] " + result.toString();
        }

        log.info("✅ [API SUCCESS] {} {} | Успішно за {} ms | \n👈 ВІДПОВІДЬ ФРОНТЕНДУ (JSON):\n{}",
                httpMethod, uri, executionTime, jsonResponse);

        return result;
    }
}
