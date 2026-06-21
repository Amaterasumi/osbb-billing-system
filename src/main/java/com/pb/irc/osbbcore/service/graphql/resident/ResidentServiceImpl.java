package com.pb.irc.osbbcore.service.graphql.resident;

public class ResidentServiceImpl {
    public Resident createResidentAndApartment(CreateResidentInput input, String userId) {
        // 1. Парсим ФИО на Фамилию, Имя, Отчество
        String[] nameParts = input.getFullName().trim().split("\\s+");

        String lastName = nameParts.length > 0 ? nameParts[0] : "";
        String firstName = nameParts.length > 1 ? nameParts[1] : "";
        String middleName = nameParts.length > 2 ? nameParts[2] : null;

        // Если ввели только одно слово, подстрахуемся
        if (firstName.isEmpty()) {
            firstName = "Не вказано";
        }

        // 2. Логика сохранения в БД через репозитории:
        // a) Создаем и сохраняем ApartmentEntity (area_total, account_number, number)
        // b) Создаем и сохраняем ResidentEntity (last_name, first_name, middle_name, phone, email)
        // c) Связываем их в промежуточной таблице (например, apartment_residents)

        // 3. Возвращаем GraphQL модель
        return Resident.newBuilder()
                .id(1) // Сгенерированный вашей БД Serial ID жильца
                .lastName(lastName)
                .firstName(firstName)
                .middleName(middleName)
                .phone(input.getPhone())
                .email(input.getEmail())
                .build();
    }
}
