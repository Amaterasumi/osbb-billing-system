package com.pb.irc.osbbcore.controller.graphql;

import com.netflix.dgs.codegen.generated.types.CreateTariffInput;
import com.netflix.dgs.codegen.generated.types.Tariff;
import com.pb.irc.osbbcore.service.TariffService; // Твой новый сервис для тарифов
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class TariffMutationDataFetcher {

    private final TariffService tariffService;

    @MutationMapping
    public Tariff createTariff(@Argument CreateTariffInput input) {
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("💰 Мутация: Создание тарифа '{}' на сумму {} для OSBB ID {} пользователем {}",
                input.getName(), input.getAmount(), input.getOsbbId(), currentUserId);

        // Делегируем бизнес-логику в сервис тарифов
        // Там будет проверка: "А имеет ли этот юзер доступ к управлению этим OSBB?"
        return tariffService.createTariff(input, currentUserId);
    }
}
