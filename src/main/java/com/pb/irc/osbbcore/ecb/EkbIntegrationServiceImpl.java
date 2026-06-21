package com.pb.irc.osbbcore.ecb;

import com.pb.irc.osbbcore.ecb.dto.EkbOsbbDetailsDto;
import com.pb.irc.osbbcore.ecb.dto.EkbOsbbListItemDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EkbIntegrationServiceImpl implements EkbIntegrationService {

    private final WebClient ekbWebClient; // Настроенный WebClient инжектится из конфигурации

    @Override
    public List<EkbOsbbListItemDto> getOsbbListByUserId(String userId) {
        log.info("🌐 Внутренний вызов ЕКБ: Получение списка ОСББ для пользователя {}", userId);

        try {
            return ekbWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/internal/users/{userId}/osbb")
                            .build(userId))
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<EkbOsbbListItemDto>>() {})
                    .block(); // Синхронно ждем ответ от ЕКБ
        } catch (Exception e) {
            log.error("❌ Ошибка ЕКБ при получении списка ОСББ для пользователя {}: {}", userId, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Ошибка интеграции с ЕКБ");
        }
    }

    @Override
    public EkbOsbbDetailsDto getOsbbDetailsWithAccessCheck(int ekbId, String userId) {
        log.info("🌐 Внутренний вызов ЕКБ: Запрос деталей ОСББ {} для пользователя {}", ekbId, userId);

        try {
            return ekbWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/internal/osbb/{ekbId}")
                            .queryParam("checkedUserId", userId) // ЕКБ на своей стороне проверит права этого юзера
                            .build(ekbId))
                    .retrieve()
                    // Если ЕКБ ответит 403, значит у пользователя перестал быть доступ к этому дому
                    .onStatus(HttpStatus.FORBIDDEN::equals, response -> {
                        log.warn("⚠️ ЕКБ сообщил: у пользователя {} нет прав на ОСББ {}", userId, ekbId);
                        return java.util.concurrent.CompletableFuture.failedFuture(
                                new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ к ОСББ в системе ЕКБ запрещен")
                        ).thenApply(x -> null);
                    })
                    .bodyToMono(EkbOsbbDetailsDto.class)
                    .block();
        } catch (Exception e) {
            log.error("❌ Ошибка ЕКБ при получении деталей ОСББ {}: {}", ekbId, e.getMessage());
            throw e;
        }
    }
}
