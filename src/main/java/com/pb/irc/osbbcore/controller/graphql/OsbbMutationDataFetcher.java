package com.pb.irc.osbbcore.controller.graphql;


import com.netflix.dgs.codegen.generated.types.CreateOsbbManualInput;
import com.netflix.dgs.codegen.generated.types.Osbb;
import com.pb.irc.osbbcore.service.graphql.osbb.OsbbService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;

@Slf4j
@Controller
@RequiredArgsConstructor
public class OsbbMutationDataFetcher {

    private final OsbbService osbbService;

    /**
     * 1) Мутация создания вручную
     */
    @MutationMapping
    public Osbb createOsbbManual(@Argument CreateOsbbManualInput input) {
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("📝 Мутация: Создание ОСББ вручную '{}' пользователем {}", input.getName(), currentUserId);

        return osbbService.createOsbbManual(input, currentUserId);
    }

    /**
     * 2) Мутация создания из ЕКБ
     */
    @MutationMapping
    public Osbb createOsbbFromEkb(@Argument int ekbId) {
        String currentUserId = SecurityContextHolder.getContext().getAuthentication().getName();
        log.info("⚡ Мутация: Импорт ОСББ из ЕКБ с ekbId={} пользователем {}", ekbId, currentUserId);

        return osbbService.createOsbbFromEkb(ekbId, currentUserId);
    }
}
