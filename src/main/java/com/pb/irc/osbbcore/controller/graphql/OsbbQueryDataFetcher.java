package com.pb.irc.osbbcore.controller.graphql;


import com.netflix.dgs.codegen.generated.types.Osbb;
//import com.netflix.graphql.dgs.DgsComponent;
//import com.netflix.graphql.dgs.DgsQuery;
//import com.netflix.graphql.dgs.InputArgument;
import com.pb.irc.osbbcore.ecb.EkbIntegrationService;
import com.pb.irc.osbbcore.service.graphql.osbb.OsbbService;
import lombok.RequiredArgsConstructor;
// 🍏 Новые импорты от Spring
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class OsbbQueryDataFetcher {

    private final OsbbService osbbService; // Спринг сам подставит нужную реализацию (мок или реал)
    private final EkbIntegrationService ekbService;

    @QueryMapping
    public List<Osbb> osbbList() {
        return osbbService.getOsbbList();
    }

    /**
     * КЕЙС 2: Вызов для формы поиска/актуализации. Наша БД + ЕКБ.
     */
    @QueryMapping
    public List<Osbb> syncAndSearchOsbbList() {

        // 1. Ищем, что у нас уже есть в локальной БД по этому ЕДРПОУ
        List<Osbb> localOsbbs = osbbService.getOsbbList();

        // 2. Идем во внешний ЕКБ банка по сети, чтобы взять эталонные данные
        EkbOsbbData ekbData = ekbService.fetchDataFromBankEkb(edrpou);

        // 3. Бизнес-логика: объединяем, обновляем статусы в нашей БД и возвращаем актуальный DTO
        return osbbService.mergeAndSyncWithEkb(localOsbbs, ekbData);
    }

    @QueryMapping
    public Osbb osbbDetails(@Argument String id) {
        return osbbService.getOsbbDetails(id);
    }
}
