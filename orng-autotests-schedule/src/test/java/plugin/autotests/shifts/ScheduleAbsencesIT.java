package plugin.autotests.shifts;

import java.time.*;
import java.util.*;
import java.util.stream.*;

import com.fasterxml.jackson.databind.*;
import io.qameta.allure.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.*;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.api.Assertions.*;

import plugin.autotests.*;
import plugin.autotests.auth.util.*;
import plugin.autotests.factory.*;
import plugin.autotests.util.*;

@SpringBootTest
@Epic("orng-schedule-service")
@Owner("Egorova Ksenia")
public class ScheduleAbsencesIT extends ScheduleBaseTestIT {

    @Autowired
    private ScheduleTestDataFactory scheduleTestDataFactory;

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T112")
    @DisplayName("[Positive] Создание однодневного отсутствия линейному сотруднику (РО)")
    @Description("Получить свободные даты сотрудника и создать ему отсутствие на 1 день")
    void testCreateAbsencePositiveByOfficeHead() throws Exception {
        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        long employeeId = Long.parseLong(testData.user01Id());
        String officeId = testData.officeIdByAdmin1();

        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание офиса",
            () -> get("/schedules/by-office/" + officeId + "?year=2026&month=3")
        );

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());
        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = scheduleTestDataFactory.collectBusyDates(
            scheduleJson,
            shiftsJson,
            employeeId);

        List<LocalDate> freeDates = new ArrayList<>();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(1);

        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {

            DayOfWeek day = date.getDayOfWeek();

            boolean isWeekend =
                day == DayOfWeek.SATURDAY ||
                day == DayOfWeek.SUNDAY;

            if (!busyDates.contains(date) && !isWeekend) {
                freeDates.add(date);
            }

            if (freeDates.size() == 1) {
                break;
            }
        }

        if (freeDates.isEmpty()) {
            throw new IllegalStateException("Нет свободных дат для создания отсутствия");
        }

        LocalDate freeDate = freeDates.getFirst();

        Map<String, Object> requestBody = Map.of(
            "employeeId", employeeId,
            "absenceTypeId", 1,
            "startOn", freeDate.toString(),
            "endOn", freeDate.toString()
        );

        var response = Allure.step(
            "Создаем отсутствие на дату " + freeDate,
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    201,
                    response.statusCode(),
                    "Отсутствие должно успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        JsonNode createdAbsence = json.get(0);

        Allure.step(
            "Проверяем тело ответа созданного отсутствия", () -> {
                assertEquals(
                    employeeId,
                    createdAbsence.get("employeeId").asLong(),
                    "employeeId совпадает");
                assertEquals(
                    freeDate.toString(),
                    createdAbsence.get("absentOn").asText(),
                    "absentOn совпадает");
                assertEquals(
                    1,
                    createdAbsence.get("absenceType").get("id").asInt(),
                    "absenceTypeId совпадает");
            });

        long createdAbsenceId = createdAbsence
            .get("id")
            .asLong();

        Allure.step(
            "Удаляем созданное отсутствие",
            () -> {
                var deleteResponse = delete("/absences?id=" + createdAbsenceId);
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + deleteResponse.statusCode());
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T113")
    @DisplayName("[Positive] Создание многодневного отсутствия линейному сотруднику (РО)")
    @Description("Получить свободные даты сотрудника и создать ему отсутствие на несколько дней")
    void testCreateAbsencesPositiveByOfficeHead() throws Exception {
        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        long employeeId = Long.parseLong(testData.user01Id());
        String officeId = testData.officeIdByAdmin1();

        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание офиса",
            () -> get("/schedules/by-office/" + officeId + "?year=2026&month=3")
        );

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());
        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = scheduleTestDataFactory.collectBusyDates(
            scheduleJson,
            shiftsJson,
            employeeId);

        List<LocalDate> freeDates = new ArrayList<>();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(1);

        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {

            DayOfWeek day = date.getDayOfWeek();

            boolean isWeekend =
                day == DayOfWeek.SATURDAY ||
                day == DayOfWeek.SUNDAY;

            if (!busyDates.contains(date) && !isWeekend) {
                freeDates.add(date);
            }
        }

        if (freeDates.isEmpty()) {
            throw new IllegalStateException("Нет свободных нескольких дат для создания смены");
        }

        List<List<LocalDate>> consecutiveFreeRanges = new ArrayList<>();
        List<LocalDate> currentRange = new ArrayList<>();
        for (int i = 0; i < freeDates.size(); i++) {
            LocalDate date = freeDates.get(i);
            if (currentRange.isEmpty()) {
                currentRange.add(date);
            } else {
                LocalDate prevDate = currentRange.get(currentRange.size() - 1);
                if (date.equals(prevDate.plusDays(1))) {
                    currentRange.add(date);
                } else {
                    if (currentRange.size() >= 2) {
                        consecutiveFreeRanges.add(new ArrayList<>(currentRange));
                    }
                    currentRange.clear();
                    currentRange.add(date);
                }
            }
        }
        if (currentRange.size() >= 2) {
            consecutiveFreeRanges.add(currentRange);
        }

        if (consecutiveFreeRanges.isEmpty()) {
            throw new IllegalStateException("Нет последовательных свободных дней длиной минимум 2");
        }

        List<LocalDate> rangeToUse = consecutiveFreeRanges.stream()
            .max(Comparator.comparingInt(List::size))
            .orElseThrow(() -> new IllegalStateException("Нет подходящего блока свободных дней"));

        LocalDate startOn = rangeToUse.get(0);
        LocalDate endOn = rangeToUse.get(rangeToUse.size() - 1);

        Map<String, Object> requestBody = Map.of(
            "employeeId", employeeId,
            "absenceTypeId", 2,
            "startOn", startOn.toString(),
            "endOn", endOn.toString()
        );

        var response = Allure.step(
            "Создаем отсутствие",
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    201,
                    response.statusCode(),
                    "Отсутствие должно успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        List<Long> createdAbsencesIds = new ArrayList<>();
        for (JsonNode createdAbsence : json) {
            Allure.step(
                "Проверяем тело ответа для даты " + createdAbsence.get("absentOn").asText(),
                () -> {
                    assertEquals(
                        employeeId,
                        createdAbsence.get("employeeId").asLong(),
                        "employeeId совпадает");
                    assertTrue(
                        rangeToUse.contains(LocalDate.parse(createdAbsence.get("absentOn")
                            .asText())), "absentOn в пределах запроса");
                    assertEquals(
                        2,
                        createdAbsence.get("absenceType").get("id").asInt(),
                        "absenceTypeId совпадает");
                });
            createdAbsencesIds.add(createdAbsence.get("id").asLong());
        }

        Allure.step(
            "Удаляем созданное отсутствие", () -> {
                if (!createdAbsencesIds.isEmpty()) {
                    String idsParam = createdAbsencesIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                    var deleteResponse = delete("/absences?id=" + idsParam);
                    Allure.addAttachment(
                        "Удаляем созданное отсутствие",
                        "text/plain",
                        "HTTP " + deleteResponse.statusCode() + " (IDs: " + idsParam + ")"
                    );
                }
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T115")
    @DisplayName("[Positive] Создание однодневного отсутствия сотруднику группы подмены (ТМ)")
    @Description("Получить свободные даты сотрудника и создать ему отсутствие на 1 день")
    void testCreateAbsencePositiveByRM() throws Exception {
        Allure.step(
            "Вход ТМа в систему",
            () -> login(AuthRole.REGION_MANAGER)
        );

        long employeeId = Long.parseLong(testData.gp39Id());
        String regionId = testData.regionIdByRm();

        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание ТМа",
            () -> get("/schedules/by-region/" + regionId + "?year=2026&month=3")
        );

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());
        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = scheduleTestDataFactory.collectBusyDates(
            scheduleJson,
            shiftsJson,
            employeeId);

        List<LocalDate> freeDates = new ArrayList<>();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(1);

        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {

            DayOfWeek day = date.getDayOfWeek();

            boolean isWeekend =
                day == DayOfWeek.SATURDAY ||
                day == DayOfWeek.SUNDAY;

            if (!busyDates.contains(date) && !isWeekend) {
                freeDates.add(date);
            }

            if (freeDates.size() == 1) {
                break;
            }
        }

        if (freeDates.isEmpty()) {
            throw new IllegalStateException("Нет свободных дат для создания отсутствия");
        }

        LocalDate freeDate = freeDates.getFirst();

        Map<String, Object> requestBody = Map.of(
            "employeeId", employeeId,
            "absenceTypeId", 1,
            "startOn", freeDate.toString(),
            "endOn", freeDate.toString()
        );

        var response = Allure.step(
            "Создаем отсутствие на дату " + freeDate,
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    201,
                    response.statusCode(),
                    "Отсутствие должно успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        JsonNode createdAbsence = json.get(0);

        Allure.step(
            "Проверяем тело ответа созданного отсутствия", () -> {
                assertEquals(
                    employeeId,
                    createdAbsence.get("employeeId").asLong(),
                    "employeeId совпадает");
                assertEquals(
                    freeDate.toString(),
                    createdAbsence.get("absentOn").asText(),
                    "absentOn совпадает");
                assertEquals(
                    1,
                    createdAbsence.get("absenceType").get("id").asInt(),
                    "absenceTypeId совпадает");
            });

        long createdAbsenceId = createdAbsence
            .get("id")
            .asLong();

        Allure.step(
            "Удаляем созданное отсутствие",
            () -> {
                var deleteResponse = delete("/absences?id=" + createdAbsenceId);
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + deleteResponse.statusCode());
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T114")
    @DisplayName("[Positive] Создание многодневного отсутствия сотруднику группы подмены (ТМ)")
    @Description("Получить свободные даты сотрудника и создать ему отсутствие на несколько дней")
    void testCreateAbsencesPositiveByRM() throws Exception {
        Allure.step(
            "Вход ТМа в систему",
            () -> login(AuthRole.REGION_MANAGER)
        );

        long employeeId = Long.parseLong(testData.gp39Id());
        String regionId = testData.regionIdByRm();

        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание ТМа",
            () -> get("/schedules/by-region/" + regionId + "?year=2026&month=3")
        );

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());
        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = scheduleTestDataFactory.collectBusyDates(
            scheduleJson,
            shiftsJson,
            employeeId);

        List<LocalDate> freeDates = new ArrayList<>();

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(1);

        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {

            DayOfWeek day = date.getDayOfWeek();

            boolean isWeekend =
                day == DayOfWeek.SATURDAY ||
                day == DayOfWeek.SUNDAY;

            if (!busyDates.contains(date) && !isWeekend) {
                freeDates.add(date);
            }
        }

        if (freeDates.isEmpty()) {
            throw new IllegalStateException("Нет свободных нескольких дат для создания смены");
        }

        List<List<LocalDate>> consecutiveFreeRanges = new ArrayList<>();
        List<LocalDate> currentRange = new ArrayList<>();
        for (int i = 0; i < freeDates.size(); i++) {
            LocalDate date = freeDates.get(i);
            if (currentRange.isEmpty()) {
                currentRange.add(date);
            } else {
                LocalDate prevDate = currentRange.get(currentRange.size() - 1);
                if (date.equals(prevDate.plusDays(1))) {
                    currentRange.add(date);
                } else {
                    if (currentRange.size() >= 2) {
                        consecutiveFreeRanges.add(new ArrayList<>(currentRange));
                    }
                    currentRange.clear();
                    currentRange.add(date);
                }
            }
        }
        if (currentRange.size() >= 2) {
            consecutiveFreeRanges.add(currentRange);
        }

        if (consecutiveFreeRanges.isEmpty()) {
            throw new IllegalStateException("Нет последовательных свободных дней длиной минимум 2");
        }

        List<LocalDate> rangeToUse = consecutiveFreeRanges.stream()
            .max(Comparator.comparingInt(List::size))
            .orElseThrow(() -> new IllegalStateException("Нет подходящего блока свободных дней"));

        LocalDate startOn = rangeToUse.get(0);
        LocalDate endOn = rangeToUse.get(rangeToUse.size() - 1);

        Map<String, Object> requestBody = Map.of(
            "employeeId", employeeId,
            "absenceTypeId", 2,
            "startOn", startOn.toString(),
            "endOn", endOn.toString()
        );

        var response = Allure.step(
            "Создаем отсутствие",
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    201,
                    response.statusCode(),
                    "Отсутствие должно успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        List<Long> createdAbsencesIds = new ArrayList<>();
        for (JsonNode createdAbsence : json) {
            Allure.step(
                "Проверяем тело ответа для даты " + createdAbsence.get("absentOn").asText(),
                () -> {
                    assertEquals(
                        employeeId,
                        createdAbsence.get("employeeId").asLong(),
                        "employeeId совпадает");
                    assertTrue(
                        rangeToUse.contains(LocalDate.parse(createdAbsence.get("absentOn")
                            .asText())), "absentOn в пределах запроса");
                    assertEquals(
                        2,
                        createdAbsence.get("absenceType").get("id").asInt(),
                        "absenceTypeId совпадает");
                });
            createdAbsencesIds.add(createdAbsence.get("id").asLong());
        }

        Allure.step(
            "Удаляем созданное отсутствие", () -> {
                if (!createdAbsencesIds.isEmpty()) {
                    String idsParam = createdAbsencesIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                    var deleteResponse = delete("/absences?id=" + idsParam);
                    Allure.addAttachment(
                        "Удаляем созданное отсутствие",
                        "text/plain",
                        "HTTP " + deleteResponse.statusCode() + " (IDs: " + idsParam + ")"
                    );
                }
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T116")
    @DisplayName("[Negative] Коллизия отсутствий -> 409 (РО)")
    @Description("Нельзя в один день создать несколько отсутствий")
    void testCreateSameAbsenceNegativeByOfficeHead() throws Exception {
        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        long employeeId = Long.parseLong(testData.userWithAbsencesId());
        String officeId = testData.officeIdByAdmin1();

        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание офиса",
            () -> get("/schedules/by-office/" + officeId + "?year=2026&month=3")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());

        Set<LocalDate> busyDates = scheduleTestDataFactory.collectAbsenceDatesFromSchedule(
            scheduleJson,
            employeeId);
        List<LocalDate> listBusyDates = new ArrayList<>(busyDates);
        LocalDate busyDate = listBusyDates.getFirst();

        Map<String, Object> requestBody = Map.of(
            "employeeId", employeeId,
            "absenceTypeId", 1,
            "startOn", busyDate.toString(),
            "endOn", busyDate.toString()
        );

        var response = Allure.step(
            "Создаем отсутствие на дату " + busyDate,
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    409,
                    response.statusCode(),
                    "В один день может быть только одно отсутствие");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
    }

    @ParameterizedTest(name = "{2} -> ожидается {1}")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Security")
    @Tag("security")
    @TmsLink("ORNG-T117")
    @DisplayName("[Security] Права доступа")
    @Description("Проверить права доступа эндпоинта post /absences")
    @ArgumentsSource(ScheduleTestDataProvider.PostShiftAccessProvider.class)
    void testCreateAbsenceAccess(
        AuthRole role,
        int expectedStatus,
        String description
    ) {

        Map<String, Object> requestBody = Map.of(
            "employeeId", testData.user01Id(),
            "absenceTypeId", 1,
            "startOn", "2026-05-01",
            "endOn", "2026-05-02"
        );

        if (role != null) {
            Allure.step(
                "Вход в систему с ролью " + role,
                () -> login(role)
            );
            var response = Allure.step(
                "Создаем отсутствие",
                () -> post("/absences", requestBody)
            );
            Allure.step(
                "Проверяем статус ответа",
                () -> assertEquals(
                    expectedStatus,
                    response.statusCode(),
                    "Ожидался статус " + expectedStatus
                )
            );
        } else {
            Allure.step("Запрос без авторизации");
            var response = Allure.step(
                "Создаем отсутствие",
                () -> postWithoutAuth("/absences", requestBody)
            );
            Allure.step(
                "Проверяем статус ответа",
                () -> assertEquals(
                    expectedStatus,
                    response.statusCode(),
                    "Ожидался статус " + expectedStatus
                )
            );
        }

    }

    @ParameterizedTest(name = "{2} -> ожидается {1}")
    @Severity(SeverityLevel.NORMAL)
    @Feature("post /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T118")
    @DisplayName("[Negative] Проверка валидации создания отсутствий (РО)")
    @ArgumentsSource(ScheduleTestDataProvider.PostAbsenceValidationProvider.class)
    void testCreateAbsenceValidation(
        Map<String, Object> requestBody,
        int expectedStatus,
        String description
    ) {

        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Создаем отсутствие",
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString()
        );

        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                expectedStatus,
                response.statusCode(),
                "Ожидался статус " + expectedStatus
            )
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T119")
    @DisplayName("[Negative] ТМ не может создавать отсутствие линейному сотруднику -> 403")
    @Description("Проверка, что у ТМа не хватает прав на создание отсутствия линейному сотруднику")
    void testPostAbsenceLinearForbiddenTM() {

        Map<String, Object> requestBody = Map.of(
            "employeeId", testData.user01Id(),
            "absenceTypeId", 1,
            "startOn", "2026-05-01",
            "endOn", "2026-05-02"
        );

        Allure.step(
            "Вход ТМа в систему",
            () -> login(AuthRole.REGION_MANAGER)
        );

        var response = Allure.step(
            "Создаем отсутствие",
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    403,
                    response.statusCode(),
                    "ТМ не должен создавать отсутствие линейному сотруднику");
            }
        );

    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T120")
    @DisplayName("[Negative] РО не может создавать отсутствие сотруднику из группы подмены -> 403")
    @Description("Проверка, что у РО не хватает прав на создание отсутствия сотруднику из группы подмены")
    void testPostAbsenceSubstitutionGroupByOfficeHead() {

        Map<String, Object> requestBody = Map.of(
            "employeeId", testData.gp39Id(),
            "absenceTypeId", 1,
            "startOn", "2026-05-01",
            "endOn", "2026-05-02"
        );

        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Создаем отсутствие",
            () -> post("/absences", requestBody)
        );

        Allure.addAttachment(
            "Request body",
            "application/json",
            requestBody.toString(),
            ".json"
        );

        Allure.step(
            "Проверяем статус ответа", () -> {
                assertEquals(
                    403,
                    response.statusCode(),
                    "РО не должен создавать отсутствие сотруднику из группы подмены");
            }
        );

    }

    @ParameterizedTest(name = "{2} -> ожидается {1}")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("delete /absences")
    @Story("Security")
    @Tag("security")
    @TmsLink("ORNG-T121")
    @DisplayName("[Security] Права доступа")
    @Description("Проверить права доступа эндпоинта delete /absences")
    @ArgumentsSource(ScheduleTestDataProvider.PostShiftAccessProvider.class)
    void testDeleteAbsenceAccess(
        AuthRole role,
        int expectedStatus,
        String description
    ) throws Exception {
        login(AuthRole.OFFICE_HEAD);
        long employeeId = Long.parseLong(testData.userWithAbsencesId());
        String officeId = testData.officeIdByAdmin1();

        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание офиса (РО)",
            () -> get("/schedules/by-office/" + officeId + "?year=2026&month=3")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());

        Set<Long> busyIds = scheduleTestDataFactory.collectAbsenceIdsFromSchedule(
            scheduleJson,
            employeeId);
        List<Long> listBusyIds = new ArrayList<>(busyIds);
        long busyId = listBusyIds.getFirst();
        logout();

        if (role != null) {
            Allure.step(
                "Вход в систему с ролью " + role,
                () -> login(role)
            );
            var response = Allure.step(
                "Удаляем отсутствие",
                () -> delete("/absences?id=" + busyId)
            );
            Allure.step(
                "Проверяем статус ответа",
                () -> assertEquals(
                    expectedStatus,
                    response.statusCode(),
                    "Ожидался статус " + expectedStatus
                )
            );
        } else {
            Allure.step("Запрос без авторизации");
            var response = Allure.step(
                "Удаляем отсутствие",
                () -> deleteWithoutAuth("/absences?id=" + busyId)
            );
            Allure.step(
                "Проверяем статус ответа",
                () -> assertEquals(
                    expectedStatus,
                    response.statusCode(),
                    "Ожидался статус " + expectedStatus
                )
            );
        }
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("delete /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T122")
    @DisplayName("[Negative] Удаление отсутствия сотрудника гп РО -> 403")
    @Description("РО не может удалять отсутствия сотрудника группы подмены")
    void testDeleteAbsenceSubstitutionGroupByOfficeHead() throws Exception {
        login(AuthRole.REGION_MANAGER);
        long employeeId = Long.parseLong(testData.gpWithAbsencesId());
        String regionId = testData.regionIdByRm();
        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание ТМа",
            () -> get("/schedules/by-region/" + regionId + "?year=2026&month=3")
        );
        logout();

        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());

        Set<Long> busyIds = scheduleTestDataFactory.collectAbsenceIdsFromSchedule(
            scheduleJson,
            employeeId);
        List<Long> listBusyIds = new ArrayList<>(busyIds);
        long busyId = listBusyIds.getFirst();

        var response = Allure.step(
            "Удаляем отсутствие",
            () -> delete("/absences?id=" + busyId)
        );
        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                403,
                response.statusCode(),
                "Ожидался статус 403"
            )
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("delete /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T123")
    @DisplayName("[Negative] Удаление отсутствия линейного сотрудника ТМ -> 403")
    @Description("ТМ не может удалять отсутствия линейного сотрудника")
    void testDeleteAbsenceLinearEmployeeByRM() throws Exception {
        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        long employeeId = Long.parseLong(testData.userWithAbsencesId());
        String officeId = testData.officeIdByAdmin1();
        var scheduleResponse = Allure.step(
            "Получить отсутствия через расписание офиса (РО)",
            () -> get("/schedules/by-office/" + officeId + "?year=2026&month=3")
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());
        logout();

        Allure.step(
            "Вход в систему в роли ТМа",
            () -> login(AuthRole.REGION_MANAGER)
        );

        Set<Long> busyIds = scheduleTestDataFactory.collectAbsenceIdsFromSchedule(
            scheduleJson,
            employeeId);
        List<Long> listBusyIds = new ArrayList<>(busyIds);
        long busyId = listBusyIds.getFirst();

        var response = Allure.step(
            "Удаляем отсутствие",
            () -> delete("/absences?id=" + busyId)
        );
        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                403,
                response.statusCode(),
                "Ожидался статус 403"
            )
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("delete /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T124")
    @DisplayName("[Negative] Удаление несуществующего отсутствия линейного сотрудника РО -> 404")
    void testDeleteInvalidIdAbsence() {
        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        long absenceId = 999999;

        Allure.step("Выбрано отсутствие для удаления: " + absenceId);

        var response = Allure.step(
            "Удаляем отсутствие",
            () -> delete("/absences?id=" + absenceId)
        );
        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                404,
                response.statusCode(),
                "Ожидался статус 404"
            )
        );
    }

    @ParameterizedTest(name = "{1}")
    @Severity(SeverityLevel.NORMAL)
    @Feature("delete /absences")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T125")
    @DisplayName("[Negative] Проверка валидации id при удалении отсутствий (РО)")
    @Description("DELETE /absences должен возвращать 400 при невалидном id")
    @ArgumentsSource(ScheduleTestDataProvider.DeleteShiftInvalidIdProvider.class)
    void testDeleteAbsenceInvalidId(String invalidId, String description) throws Exception {

        Allure.step(
            "Вход в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Удаляем отсутствие",
            () -> delete("/absences?id=" + invalidId)
        );

        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                400,
                response.statusCode(),
                "Ожидался статус 400 при невалидном id"
            )
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("get /absence-types")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T126")
    @DisplayName("[Positive] Успешное получение типов отсутствий (РО)")
    void testGetAbsenceTypesStructure() throws Exception {
        Allure.step(
            "Вход в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправляем запрос",
            () -> get("/absence-types")
        );

        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                200,
                response.statusCode()
            )
        );

        JsonNode json = objectMapper.readTree(response.body());

        assertNotNull(json);
        assertTrue(json.isArray());
        assertFalse(json.isEmpty());

        for (JsonNode absenceType : json) {
            assertTrue(absenceType.hasNonNull("id"), "Поле id должно присутствовать");
            assertTrue(absenceType.hasNonNull("code"), "Поле code должно присутствовать");
            assertTrue(absenceType.hasNonNull("name"), "Поле name должно присутствовать");

            assertFalse(absenceType.get("code").asText().isBlank(), "code не должен быть пустым");
            assertFalse(absenceType.get("name").asText().isBlank(), "name не должен быть пустым");
        }
    }

}
