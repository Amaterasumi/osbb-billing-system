package com.pb.irc.osbbcore.service.graphql.osbb;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.netflix.dgs.codegen.generated.types.*;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
@ConditionalOnProperty(name = "osbb.mock.enabled", havingValue = "true") // 🌟 Включается только по флагу!
public class OsbbMockServiceImpl implements OsbbService {

    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    private final List<Osbb> mockStorage = new ArrayList<>();

    @PostConstruct
    public void initMocks() {
        log.info("🤖 Инициализация Mock-сервиса ОСББ. Чтение данных из JSON...");
        try {
            InputStream inputStream = resourceLoader.getResource("classpath:mocks/osbb-data.json").getInputStream();
            List<Map<String, Object>> rawData = objectMapper.readValue(inputStream, new TypeReference<>() {});

            for (Map<String, Object> item : rawData) {
                mockStorage.add(mapToOsbb(item));
            }
            log.info("🤖 Успешно загружено {} моковых объектов ОСББ", mockStorage.size());
        } catch (Exception e) {
            log.error("💥 Ошибка загрузки моков из JSON файла", e);
        }
    }

    @Override
    public List<Osbb> getOsbbList() {
        log.info("🤖 [MOCK] Возврат списка всех ОСББ");
        return mockStorage;
    }

    @Override
    public Osbb getOsbbDetails(String id) {
        log.info("🤖 [MOCK] Поиск ОСББ по id: {}", id);
        return mockStorage.stream()
                .filter(osbb -> id.equals(osbb.getId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Mock OSBB not found with id: " + id));
    }

    @Override
    public Osbb createOsbbManual(CreateOsbbManualInput input) {
        log.info("🤖 [MOCK] Добавление нового ОСББ вручную в кэш моков: {}", input.getName());

// Генерируем случайный числовой ID (в пределах Integer)
        int generatedId = java.util.concurrent.ThreadLocalRandom.current().nextInt(1000, 9999);

        // Красиво собираем адрес через Builder, чтобы не ругался конструктор
        Address mockAddress = Address.newBuilder()
                .id(String.valueOf(generatedId + 1))
                .cityType(CityType.CITY)
                .cityName("Дніпро")
                .streetType(StreetType.STREET)
                .streetName("Центральна")
                .houseNumber("1")
                .fullAddress("м. Дніпро, вул. Центральна, буд. 1")
                .build();

        Osbb newOsbb = Osbb.newBuilder()
                .id(String.valueOf(generatedId)) // Теперь это чистый Integer
                .ekbId(null)     // Для мануального ввода ЕКБ изначально null
                .name(input.getName())
                .status(OsbbStatus.MANUAL_ENTRY)
                .legalAddress(mockAddress) // Установили наш собранный адрес
                .buildings(List.of())      // Массив не может быть null, возвращаем пустой список
                .files(List.of())          // Изначально файлов нет — пустой список
                .build();

        mockStorage.add(newOsbb);
        return newOsbb;
    }

    // Вспомогательный метод маппинга из сырой мапы в строгий DGS Record
    private Osbb mapToOsbb(Map<String, Object> map) {

        // 1. Извлекаем и собираем вложенный юридический адрес
        Map<String, Object> legalAddrMap = (Map<String, Object>) map.get("legalAddress");
        Address legalAddress = Address.newBuilder()
                .id(String.valueOf(legalAddrMap.get("id")))
                .cityType(CityType.valueOf((String) legalAddrMap.get("cityType")))
                .cityName((String) legalAddrMap.get("cityName"))
                .streetType(StreetType.valueOf((String) legalAddrMap.get("streetType")))
                .streetName((String) legalAddrMap.get("streetName"))
                .houseNumber((String) legalAddrMap.get("houseNumber"))
                .fullAddress((String) legalAddrMap.get("fullAddress"))
                .addressCode((String) legalAddrMap.get("addressCode"))
                .build();

        // 2. Извлекаем и собираем список файлов
        List<Map<String, Object>> filesRaw = (List<Map<String, Object>>) map.get("files");
        List<Attachment> attachments = List.of();

        if (filesRaw != null) {
            attachments = filesRaw.stream().map(fileMap ->
                    Attachment.newBuilder()
                            .id(String.valueOf(fileMap.get("id")))
                            .type(FileType.valueOf((String) fileMap.get("type")))
                            .variant(FileVariant.valueOf((String) fileMap.get("variant")))
                            .fileUrl((String) fileMap.get("fileUrl"))
                            .originalName((String) fileMap.get("originalName"))
                            .mimeType((String) fileMap.get("mimeType"))
                            .sizeBytes((Integer) fileMap.get("sizeBytes"))
                            .build()
            ).toList();
        }

// 3. Собираем финальный объект Osbb по новой строгой схеме
        return Osbb.newBuilder()
                .id((String) map.get("id"))       // Число
                .ekbId((Integer) map.get("ekbId")) // Число
                .name((String) map.get("name"))
                .status(OsbbStatus.valueOf((String) map.get("status")))
                .legalAddress(legalAddress)
                .buildings(List.of())              // Пока возвращаем пустой список домов
                .files(attachments)                // Наш список смапленных файлов
                .build();
    }
}
