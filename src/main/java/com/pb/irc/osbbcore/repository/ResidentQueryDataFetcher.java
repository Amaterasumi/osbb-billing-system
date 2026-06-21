package com.pb.irc.osbbcore.repository;

import com.netflix.dgs.codegen.generated.types.Resident;
import com.pb.irc.osbbcore.entity.BillingBalanceEntity;
import com.pb.irc.osbbcore.entity.ResidentEntity;
import com.pb.irc.osbbcore.repository.BillingBalanceRepository;
import com.pb.irc.osbbcore.repository.ResidentRepository;
import graphql.schema.DataFetchingEnvironment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ResidentQueryDataFetcher {

    private final ResidentRepository residentRepository;
    private final BillingBalanceRepository billingBalanceRepository;

    @QueryMapping
    public List<Resident> residentsList(@Argument int osbbId,
                                        @Argument String period,
                                        DataFetchingEnvironment env) {

        log.info("🔍 Получение списка жильцов для OSBB {}", osbbId);

        // 1. Извлекаем базовых жильцов из базы данных
        List<ResidentEntity> residents = residentRepository.findAllByOsbbId(osbbId);

        // 2. ДИНАМИЧЕСКАЯ ПРОВЕРКА: Проверяем, запросил ли фронтенд финансовые поля
        boolean requestedFinancials = env.getSelectionSet().contains("accrued")
                || env.getSelectionSet().contains("paid")
                || env.getSelectionSet().contains("balance");

        // Карта для финансовых данных (ID квартиры -> Сальдо)
        Map<Integer, BillingBalanceEntity> balancesMap = List.of().stream().collect(Collectors.toMap(x -> x, x -> x));

        if (requestedFinancials && period != null) {
            log.info("💰 Фронтенд ЗАПРОСИЛ финансовые поля за период {}. Делаем дополнительный вызов БД!", period);

            // Делаем ОДИН пакетный запрос в базу за балансами всех квартир этого ОСББ за указанный месяц
            List<BillingBalanceEntity> balances = billingBalanceRepository.findAllByOsbbIdAndPeriod(osbbId, period);

            // Группируем в карту для быстрого O(1) поиска при маппинге
            balancesMap = balances.stream()
                    .collect(Collectors.toMap(BillingBalanceEntity::getApartmentId, b -> b));
        } else {
            log.info("🍃 Фронтенд НЕ запрашивал финансы (или не указал период). Экономим ресурсы, вызова биллинга БД нет.");
        }

        // 3. Собираем финальный GraphQL ответ
        Map<Integer, BillingBalanceEntity> finalBalancesMap = balancesMap;

        return residents.stream().map(entity -> {
            var builder = Resident.newBuilder()
                    .id(entity.getId())
                    .lastName(entity.getLastName())
                    .firstName(entity.getFirstName())
                    .middleName(entity.getMiddleName())
                    .phone(entity.getPhone())
                    .email(entity.getEmail());

            // Если данные по биллингу загружались, агрегируем их по квартирам жильца
            if (requestedFinancials && period != null) {
                double accrued = 0;
                double paid = 0;
                double balance = 0;

                for (var apartment : entity.getApartments()) {
                    BillingBalanceEntity b = finalBalancesMap.get(apartment.getId());
                    if (b != null) {
                        accrued += b.getAccruedTotal().doubleValue();
                        paid += b.getPaidTotal().doubleValue();
                        balance += b.getClosingBalance().doubleValue();
                    }
                }

                // Проставляем цифры
                builder.accrued(accrued).paid(paid).balance(balance);
            }

            return builder.build();
        }).toList();
    }
}
