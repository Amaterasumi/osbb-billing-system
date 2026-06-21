package com.pb.irc.osbbcore.controller.rest;

import com.pb.irc.osbbcore.dto.UserSessionDto;
import com.pb.irc.osbbcore.dto.files.ImportResidentsResponseDto;
import com.pb.irc.osbbcore.exception.AccessDeniedException;
import com.pb.irc.osbbcore.service.residentfiles.ResidentFilesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/osbb/{osbbId}/residents")
@Tag(name = "Управління файлами мешканців", description = "Ендпоінти для імпорту та експорту списків мешканців через Excel")
public class ResidentFilesController {

    private final ResidentFilesService residentFilesService;

    public ResidentFilesController(ResidentFilesService residentFilesService) {
        this.residentFilesService = residentFilesService;
    }

    @PostMapping("/import")
    // 🌟 Описание самой операции
    @Operation(
            summary = "Імпорт мешканців з Excel-файлу",
            description = "Приймає Excel-файл (.xlsx), валідує його структуру, створює квартири/мешканців та повертає статистику обробки. Потрібна авторизація."
    )
    // 🌟 Описание всех возможных статус-ответов сервера
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Файл успішно оброблено",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ImportResidentsResponseDto.class))),
            @ApiResponse(responseCode = "401", description = "Відсутня або недійсна сесійна кука", content = @Content),
            @ApiResponse(responseCode = "403", description = "Немає прав доступу до вказаного ОСББ", content = @Content),
            @ApiResponse(responseCode = "500", description = "Внутрішня помилка сервера або критичний збій", content = @Content),
            @ApiResponse(responseCode = "501", description = "Метод ще не реалізований в сервісі", content = @Content)
    })
    public ResponseEntity<ImportResidentsResponseDto> importResidents(
            @Parameter(description = "Унікальний ідентифікатор ОСББ", example = "111")
            @PathVariable String osbbId,
            @Parameter(description = "Excel-файл зі списком мешканців для завантаження")
            @RequestParam("file") MultipartFile file,
            @Parameter(hidden = true)
            UserSessionDto session) { // Наш автоматический резолвер сессии

        // 🔒 Проверка безопасности БЕЗ текстов в коде (через Енам + Эксепшн)
        if (!osbbId.equals(session.getOsbbId())) {
            throw new AccessDeniedException();
        }

        ImportResidentsResponseDto response = residentFilesService.importResidents(osbbId, file);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/export")
    @Operation(
            summary = "Експорт списку мешканців в Excel",
            description = "Генерує та вивантажує актуальний Excel-файл (.xlsx) із даними всіх мешканців та їх сальдо для вказаного ОСББ."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Excel-файл успішно згенеровано та передано",
                    content = @Content(mediaType = "application/octet-stream")),
            @ApiResponse(responseCode = "401", description = "Відсутня або недійсна сесійна кука", content = @Content),
            @ApiResponse(responseCode = "403", description = "Немає прав доступу до вказаного ОСББ", content = @Content),
            @ApiResponse(responseCode = "501", description = "Метод ще не реалізований", content = @Content)
    })
    public ResponseEntity<byte[]> exportResidents(
            @Parameter(description = "Унікальний ідентифікатор ОСББ", example = "111")
            @PathVariable String osbbId,
            @Parameter(hidden = true)
            UserSessionDto session) {

        if (!osbbId.equals(session.getOsbbId())) {
            throw new AccessDeniedException();
        }

        byte[] excelBytes = residentFilesService.exportResidents(osbbId);

        // 🗓️ Формируем красивое уникальное имя файла: residents_osbb-111_2026-06-08.xlsx
        String currentDate = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String dynamicFileName = String.format("residents_osbb-%s_%s.xlsx", osbbId, currentDate);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + dynamicFileName)
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excelBytes);
    }
}
