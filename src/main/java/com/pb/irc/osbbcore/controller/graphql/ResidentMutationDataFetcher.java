package com.pb.irc.osbbcore.controller.graphql;

import com.netflix.dgs.codegen.generated.types.CreateResidentInput;
import com.netflix.dgs.codegen.generated.types.Resident;
import com.pb.irc.osbbcore.service.ResidentService; // Твой новый сервис для жильцов
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ResidentMutationDataFetcher {

    private final ResidentService residentService;

    @MutationMapping
    public Resident createResident(@Argument CreateResidentInput input) {
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("👤 Мутация: Создание жильца '{}', кв. №{}, л/с {} пользователем {}",
                input.getFullName(), input.getApartmentNumber(), input.getAccountNumber(), currentUserId);

        // Передаем обработку в сервис
        return residentService.createResidentAndApartment(input, currentUserId);
    }
}