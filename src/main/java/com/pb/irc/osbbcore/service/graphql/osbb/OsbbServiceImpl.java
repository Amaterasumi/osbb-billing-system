package com.pb.irc.osbbcore.service.graphql.osbb;

import com.netflix.dgs.codegen.generated.types.Address;
import com.netflix.dgs.codegen.generated.types.CreateOsbbManualInput;
import com.netflix.dgs.codegen.generated.types.Osbb;
import com.netflix.dgs.codegen.generated.types.OsbbStatus;
import com.pb.irc.osbbcore.ecb.dto.EkbOsbbDetailsDto;
import com.pb.irc.osbbcore.ecb.dto.EkbOsbbListItemDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@Slf4j
@ConditionalOnProperty(name = "osbb.mock.enabled", havingValue = "false", matchIfMissing = true)
public class OsbbServiceImpl implements OsbbService {

    @Override
    public List<Osbb> getOsbbList() {
        log.info("💼 Вызов реального бизнес-сервиса списка ОСББ");
        // TODO: Добавить вызов репозитория/БД
        // 1. Получаем ID текущего пользователя из контекста безопасности банка
        String currentUserId = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();

        // 2. Идем во внутренний ЕКБ за списком доступных этому пользователю ОСББ
        log.info("🌐 Запрос доступных ОСББ в ЕКБ для пользователя: {}", currentUserId);
        List<EkbOsbbListItemDto> ekbOsbbList = ekbClient.getOsbbListByUserId(currentUserId);

        // Вытягиваем все числовые ekbId, которые вернул ЕКБ
        List<Integer> ekbIdsFromExternalSystem = ekbOsbbList.stream()
                .map(EkbOsbbListItemDto::ekbId)
                .toList();

        // 3. Вытягиваем из нашей локальной БД вообще ВСЕ ОСББ, к которым привязан этот юзер
        // (сюда попадут и ранее импортированные EKB_LINKED, и созданные вручную MANUAL_ENTRY)
        List<OsbbEntity> localOsbbEntities = osbbRepository.findAllByUserId(currentUserId);

        // 4. Сверяем данные: ищем, каких ekbId из ЕКБ еще НЕТ у нас в локальной базе
        List<Integer> alreadyImportedEkbIds = localOsbbEntities.stream()
                .map(OsbbEntity::getEkbId)
                .filter(Objects::nonNull)
                .toList();

        List<Integer> newEkbIdsToSync = ekbIdsFromExternalSystem.stream()
                .filter(ekbId -> !alreadyImportedEkbIds.contains(ekbId))
                .toList();

        // 5. По всем НОВЫМ айдишникам делаем детальный запрос в ЕКБ и сохраняем в БД
        if (!newEkbIdsToSync.isEmpty()) {
            log.info("🔄 Обнаружено {} новых ОСББ в ЕКБ. Начинаем синхронизацию...", newEkbIdsToSync.size());

            for (Integer newEkbId : newEkbIdsToSync) {
                try {
                    // Запрашиваем полные данные (ОКПО, Адрес, Лица) с проверкой прав в ЕКБ
                    EkbOsbbDetailsDto details = ekbClient.getOsbbDetailsWithAccessCheck(newEkbId, currentUserId);

                    // Сохраняем в локальную БД со статусом EKB_NEW
                    OsbbEntity savedEntity = saveNewEkbOsbbToLocalDatabase(details, currentUserId);

                    // Добавляем свежесозданную сущность в наш общий локальный список
                    localOsbbEntities.add(savedEntity);

                } catch (Exception e) {
                    // Если по какому-то одному ОСББ из ЕКБ упала ошибка (например, 403),
                    // логируем и идем дальше, чтобы не ломать весь список пользователю
                    log.error("⚠️ Не удалось синхронизировать ОСББ с ekbId={}: {}", newEkbId, e.getMessage());
                }
            }
        }

        // 6. Мапим объединенный список локальных сущностей (Entity) в GraphQL-модели (Osbb)
        return localOsbbEntities.stream()
                .map(this::convertToGraphQLModel)
                .toList();
//        return List.of();
    }

    /**
     * Маппер из Entity базы данных в сгенерированные GraphQL рекорды
     */
    private Osbb convertToGraphQLModel(OsbbEntity entity) {
        // Достаем юридический адрес из БД для этого ОСББ
        OsbbAddressEntity addrEntity = addressRepository.findByOsbbIdAndPurpose(entity.getId(), "LEGAL")
                .orElse(null);

        Address gqlAddress = null;
        if (addrEntity != null) {
            gqlAddress = Address.newBuilder()
                    .id(String.valueOf(addrEntity.getId()))
                    .cityName(addrEntity.getCityName())
                    .streetName(addrEntity.getStreetName())
                    .houseNumber(addrEntity.getHouseNumber())
                    .fullAddress(addrEntity.getFullAddressString())
                    .build();
        }

        // Собираем GraphQL-объект Osbb
        return Osbb.newBuilder()
                .id(entity.getId()) // Наш локальный Integer ID
                .ekbId(entity.getEkbId()) // Числовой ID из ЕКБ (может быть null для MANUAL_ENTRY)
                .name(entity.getName())
                .status(OsbbStatus.valueOf(entity.getStatus())) // Конвертируем строку из БД в GraphQL Enum
                .legalAddress(gqlAddress)
                .buildings(List.of()) // Сюда пойдут остальные дома, если запросят отдельно
                .files(List.of())     // Напрямую файлы здесь не тянем (их подтянет отдельный DataFetcher для оптимизации)
                .build();
    }

    @Override
    public Osbb getOsbbDetails(String id) {
        log.info("💼 Вызов реального бизнес-сервиса деталей ОСББ для id: {}", id);
        // TODO: Добавить поиск в БД
        return null;
    }

    @Override
    public Osbb createOsbbManual(CreateOsbbManualInput input) {
        log.info("💼 Вызов реального бизнес-сервиса создания ОСББ вручную");
        // TODO: Логика сохранения в БД
        return null;
    }
}
