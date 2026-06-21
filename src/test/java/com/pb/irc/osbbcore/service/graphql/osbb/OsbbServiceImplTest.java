package com.pb.irc.osbbcore.service.graphql.osbb;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OsbbServiceImplTest {

    @Mock
    private EkbClient ekbClient;

    @Mock
    private OsbbRepository osbbRepository;

    @Mock
    private OsbbAddressRepository addressRepository;

    @InjectMocks
    private OsbbServiceImpl osbbService; // Идея сама вставит сюда три мока выше

    @org.junit.jupiter.api.Test
    void getOsbbList() {

    }

    @org.junit.jupiter.api.Test
    void getOsbbDetails() {
    }

    @org.junit.jupiter.api.Test
    void createOsbbManual() {
    }

    @Test
    void getOsbbList_shouldSyncNewOsbbFromEkb() {
        // given
        String mockUserId = "test-user-123";

        // Имитируем контекст безопасности Спринга (что юзер авторизован)
        var auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(mockUserId, null);
        org.springframework.security.core.context.SecurityContextHolder.getContext().setAuthentication(auth);

        // Данные от ЕКБ
        var ekbItem = new EkbOsbbListItemDto(999888, "ОСББ Світло");
        Mockito.when(ekbClient.getOsbbListByUserId(mockUserId)).thenReturn(List.of(ekbItem));

        // В нашей базе пока пусто
        Mockito.when(osbbRepository.findAllByUserId(mockUserId)).thenReturn(new java.util.ArrayList<>());

        // Имитируем детальный ответ ЕКБ для синхронизации
        var ekbDetails = new EkbOsbbDetailsDto(999888, "ОСББ Світло", "12345678",
                new EkbAddressDto(1, "Дніпро", 1, "Поля", "1", "м. Дніпро, вул. Поля, 1"), List.of());
        Mockito.when(ekbClient.getOsbbDetailsWithAccessCheck(999888, mockUserId)).thenReturn(ekbDetails);

        // Имитируем сохранение в БД
        var savedEntity = new OsbbEntity();
        savedEntity.setId(777);
        savedEntity.setEkbId(999888);
        savedEntity.setName("ОСББ Світло");
        savedEntity.setStatus("EKB_NEW");
        Mockito.when(osbbRepository.save(Mockito.any())).thenReturn(savedEntity);

        // when (Идея подскажет вызов метода)
        List<Osbb> result = osbbService.getOsbbList();

        // then (Пишем assertions, Идея сама импортирует assertEquals)
        org.junit.jupiter.api.Assertions.assertFalse(result.isEmpty());
        org.junit.jupiter.api.Assertions.assertEquals(999888, result.get(0).getEkbId());
        org.junit.jupiter.api.Assertions.assertEquals("EKB_NEW", result.get(0).getStatus().name());

        // Проверяем, что методы сохранения реально вызывались
        Mockito.verify(osbbRepository, Mockito.times(1)).save(Mockito.any());
    }
}