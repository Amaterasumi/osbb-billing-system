package com.pb.irc.osbbcore.controller.rest;

import com.pb.irc.osbbcore.dto.UserSessionDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
//import ua.bank.osbb.dto.UserSessionDto;
//import ua.bank.osbb.services.ReceiptsService;

@RestController
@RequestMapping("/api/v1/osbb/{osbbId}/receipts")
@Tag(name = "Друк квитанцій", description = "Ендпоінти для генерації та стрімінгу PDF-квитанцій нарахувань")
public class ReceiptsController {

    private final ReceiptsService receiptsService;

    public ReceiptsController(ReceiptsService receiptsService) {
        this.receiptsService = receiptsService;
    }

    @GetMapping("/single")
    @Operation(
            summary = "Друк квитанції для однієї конкретної квартири",
            description = "Генерує PDF-квитанцію для вказаної квартири за певний місяць та стрімить її прямо в браузер. Потрібна авторизація."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "PDF-файл успішно згенеровано",
                    content = @Content(mediaType = "application/pdf")),
            @ApiResponse(responseCode = "401", description = "Відсутня або недійсна сесійна кука", content = @Content),
            @ApiResponse(responseCode = "403", description = "Немає прав доступу до вказаного ОСББ", content = @Content),
            @ApiResponse(responseCode = "404", description = "Квартиру або місяць не знайдено", content = @Content),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера при генерації PDF", content = @Content)
    })
    public ResponseEntity<Resource> getSingleReceipt(
            @Parameter(description = "Унікальний ідентифікатор ОСББ", example = "15")
            @PathVariable Integer osbbId,
            @Parameter(description = "ID квартири", example = "77")
            @RequestParam("apartmentId") Integer apartmentId,
            @Parameter(description = "ID звітного місяця", example = "101")
            @RequestParam("monthId") Integer monthId,
            @Parameter(hidden = true) UserSessionDto session) {

        Resource pdfResource = receiptsService.generateSingleReceiptPdf(osbbId, apartmentId, monthId, session);

        String fileName = String.format("Receipt_Apt_%d_Month_%d.pdf", apartmentId, monthId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(pdfResource);
    }

    @GetMapping("/mass")
    @Operation(
            summary = "Масовий друк квитанцій для всіх квартир ОСББ",
            description = "Генерує єдиний багатосторінковий PDF-файл з квитанціями всіх квартир будинку за вибраний місяць. Потрібна авторизація."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Зведений багатосторінковий PDF-файл успішно згенеровано",
                    content = @Content(mediaType = "application/pdf")),
            @ApiResponse(responseCode = "401", description = "Відсутня або недійсна сесійна кука", content = @Content),
            @ApiResponse(responseCode = "403", description = "Немає прав доступу до вказаного ОСББ", content = @Content),
            @ApiResponse(responseCode = "404", description = "Вказаний звітний місяць не знайдено", content = @Content),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера при масовій генерації", content = @Content)
    })
    public ResponseEntity<Resource> getMassReceipts(
            @Parameter(description = "Унікальний ідентифікатор ОСББ", example = "15")
            @PathVariable Integer osbbId,
            @Parameter(description = "ID звітного місяця", example = "101")
            @RequestParam("monthId") Integer monthId,
            @Parameter(hidden = true) UserSessionDto session) {

        Resource pdfResource = receiptsService.generateMassReceiptsPdf(osbbId, monthId, session);

        String fileName = String.format("All_Receipts_OSBB_%d_Month_%d.pdf", osbbId, monthId);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                // inline змушує браузер відкрити PDF у вкладці, а не скачувати на диск
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(pdfResource);
    }
}
