package com.pb.irc.osbbcore.service.graphql.user;

import com.pb.irc.osbbcore.entity.StaffEntity;
import com.pb.irc.osbbcore.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final StaffRepository staffRepository;

    /**
     * Извлекает текущего пользователя из контекста безопасности и синхронизирует с БД.
     */
    @Transactional(readOnly = true)
    public StaffEntity getOrCreateCurrentStaff(boolean includeTablePrefs) {
        // Извлекаем Login/ID пользователя из банковского токена сессии (Spring Security)
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();

        log.info("👤 Идентификация пользователя из банковской сессии: {}", userId);

        // Ищем в базе. Если пользователь зашел впервые — создаем для него дефолтный профиль
        return staffRepository.findByUserId(userId)
                .orElseGet(() -> createDefaultStaffProfile(userId));
    }

    /**
     * Собирает ФИО из составных частей сущности, обрабатывая возможные null значения.
     */
    public String buildFullName(StaffEntity staff) {
        StringBuilder sb = new StringBuilder();

        if (staff.getLastName() != null) sb.append(staff.getLastName()).append(" ");
        if (staff.getFirstName() != null) sb.append(staff.getFirstName()).append(" ");
        if (staff.getMiddleName() != null) sb.append(staff.getMiddleName());

        String fullName = sb.toString().trim();
        return fullName.isEmpty() ? "Невідомий Користувач" : fullName;
    }

    /**
     * Создает базовые настройки для нового пользователя при первом входе.
     */
    @Transactional
    public StaffEntity createDefaultStaffProfile(String userId) {
        log.info("✨ Создание нового профиля настроек для пользователя: {}", userId);

        StaffEntity newStaff = new StaffEntity();
        newStaff.setUserId(userId);
        newStaff.setFirstName(userId); // Временный дефолт, пока не подтянулись данные из ЕКБ
        newStaff.setTheme("light");
        newStaff.setLanguage("uk");
        newStaff.setTablePreferencesJson("{}"); // Пустой JSON объект по умолчанию

        return staffRepository.save(newStaff);
    }
}