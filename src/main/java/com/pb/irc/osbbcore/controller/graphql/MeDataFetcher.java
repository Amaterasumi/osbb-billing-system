package com.pb.irc.osbbcore.controller.graphql;

import com.netflix.dgs.codegen.generated.types.CurrentUser;
import com.pb.irc.osbbcore.entity.StaffEntity;
import com.pb.irc.osbbcore.service.CurrentUserService;
import com.netflix.graphql.dgs.DgsComponent;
import com.netflix.graphql.dgs.DgsQuery;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * GraphQL контроллер для получения данных о текущем авторизованном пользователе.
 */
@Slf4j
@DgsComponent
@RequiredArgsConstructor
public class MeDataFetcher {

    private final CurrentUserService currentUserService;

    /**
     * Возвращает профиль и персональные настройки текущего пользователя системы.
     * Вызывается фронтендом при инициализации приложения на первом экране.
     */
    @DgsQuery
    public CurrentUser me(DataFetchingEnvironment env) {
        log.debug("📡 Получен GraphQL запрос 'me' для инициализации интерфейса");

        // 1. Определяем, нужны ли фронтенду настройки таблиц на этом экране
        boolean isTablePrefsRequested = env.getSelectionSet().contains("tablePreferences");

        // 2. Получаем сущность пользователя через сервис
        StaffEntity staff = currentUserService.getOrCreateCurrentStaff(isTablePrefsRequested);

        // 3. Формируем красивое полное имя (ПІБ)
        String fullName = currentUserService.buildFullName(staff);

        // 4. Собираем и возвращаем строго типизированный ответ GraphQL
        return CurrentUser.newBuilder()
                .id(staff.getId())
                .fullName(fullName)
                .theme(staff.getTheme() != null ? staff.getTheme() : "light")
                .language(staff.getLanguage() != null ? staff.getLanguage() : "uk")
                .tablePreferences(staff.getTablePreferencesJson()) // будет null, если не запрашивали
                .build();
    }
}
