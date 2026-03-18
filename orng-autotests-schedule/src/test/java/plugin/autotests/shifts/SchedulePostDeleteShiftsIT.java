package plugin.autotests.shifts;

import java.time.*;
import java.time.format.*;
import java.time.temporal.*;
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
public class SchedulePostDeleteShiftsIT extends ScheduleBaseTestIT {

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T96")
    @DisplayName("[Positive] Создание одной смены линейному сотруднику (РО)")
    @Description("Получить свободные даты сотрудника и создать смену в рабочее время офиса")
    void testCreateShiftPositiveByOfficeHead() throws Exception {
        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        String employeeId = testData.user01Id();

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника за текущий месяц",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = new HashSet<>();

        for (JsonNode office : shiftsJson) {
            for (JsonNode shift : office.path("shifts")) {
                LocalDate date = LocalDate.parse(
                    shift.get("scheduledOn").asText()
                );
                busyDates.add(date);
            }
        }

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
            throw new IllegalStateException("Нет свободных дат для создания смены");
        }

        LocalDate freeDate = freeDates.getFirst();

        Map<String, Object> requestBody = Map.of(
            "employeeId", Long.parseLong(employeeId),
            "officeId", testData.officeIdByAdmin1(),
            "startOn", freeDate.toString(),
            "endOn", freeDate.toString(),
            "startAt", "09:00",
            "endAt", "18:00"
        );

        var response = Allure.step(
            "Создаем смену на дату " + freeDate,
            () -> post("/shifts", requestBody)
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
                    "Смена должна успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        JsonNode createdShift = json.get(0);

        Allure.step(
            "Проверяем тело ответа созданной смены", () -> {
                assertEquals(
                    Long.parseLong(employeeId),
                    createdShift.get("employeeId").asLong(),
                    "employeeId совпадает");
                assertEquals(
                    Long.parseLong(testData.officeIdByAdmin1()),
                    createdShift.get("officeId").asLong(),
                    "officeId совпадает");
                assertEquals(
                    freeDate.toString(),
                    createdShift.get("scheduledOn").asText(),
                    "scheduledOn совпадает");
                assertEquals(
                    "09:00:00",
                    createdShift.get("startAt").asText(),
                    "startAt совпадает");
                assertEquals("18:00:00", createdShift.get("endAt").asText(), "endAt совпадает");
            });

        long createdShiftId = createdShift
            .get("id")
            .asLong();

        Allure.step(
            "Удаляем созданные смены",
            () -> {
                var deleteResponse = delete("/shifts?id=" + createdShiftId);
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + deleteResponse.statusCode());
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T97")
    @DisplayName("[Positive] Создание нескольких смен линейному сотруднику (РО)")
    @Description("Получить свободные даты сотрудника и создать смены в рабочее время офиса")
    void testCreateShiftsPositiveByOfficeHead() throws Exception {
        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        String employeeId = testData.user01Id();

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника за текущий месяц",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = new HashSet<>();

        for (JsonNode office : shiftsJson) {
            for (JsonNode shift : office.path("shifts")) {
                LocalDate date = LocalDate.parse(
                    shift.get("scheduledOn").asText()
                );
                busyDates.add(date);
            }
        }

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
                    consecutiveFreeRanges.add(new ArrayList<>(currentRange));
                    currentRange.clear();
                    currentRange.add(date);
                }
            }
        }
        if (!currentRange.isEmpty()) {
            consecutiveFreeRanges.add(new ArrayList<>(currentRange));
        }
        List<LocalDate> rangeToUse = consecutiveFreeRanges.get(0);

        LocalDate startOn = rangeToUse.get(0);
        LocalDate endOn = rangeToUse.get(rangeToUse.size() - 1);

        Map<String, Object> requestBody = Map.of(
            "employeeId", Long.parseLong(employeeId),
            "officeId", testData.officeIdByAdmin1(),
            "startOn", startOn.toString(),
            "endOn", endOn.toString(),
            "startAt", "09:00",
            "endAt", "18:00"
        );

        var response = Allure.step(
            "Создаем смены",
            () -> post("/shifts", requestBody)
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
                    "Смены должны успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        List<Long> createdShiftIds = new ArrayList<>();
        for (JsonNode createdShift : json) {
            Allure.step(
                "Проверяем тело ответа для даты " + createdShift.get("scheduledOn").asText(),
                () -> {
                    assertEquals(
                        Long.parseLong(employeeId),
                        createdShift.get("employeeId").asLong(),
                        "employeeId совпадает");
                    assertEquals(
                        Long.parseLong(testData.officeIdByAdmin1()),
                        createdShift.get("officeId").asLong(),
                        "officeId совпадает");
                    assertTrue(
                        rangeToUse.contains(LocalDate.parse(createdShift.get("scheduledOn")
                            .asText())), "scheduledOn в пределах запроса");
                    assertEquals(
                        "09:00:00",
                        createdShift.get("startAt").asText(),
                        "startAt совпадает");
                    assertEquals("18:00:00", createdShift.get("endAt").asText(), "endAt совпадает");
                });
            createdShiftIds.add(createdShift.get("id").asLong());
        }

        Allure.step(
            "Удаляем созданные смены", () -> {
                if (!createdShiftIds.isEmpty()) {
                    String idsParam = createdShiftIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                    var deleteResponse = delete("/shifts?id=" + idsParam);
                    Allure.addAttachment(
                        "Удаляем созданные смены",
                        "text/plain",
                        "HTTP " + deleteResponse.statusCode() + " (IDs: " + idsParam + ")"
                    );
                }
            });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T98")
    @DisplayName("[Positive] Создание одной смены сотруднику группы подмены (ТМ)")
    @Description("Получить свободные даты сотрудника и создать смену в рабочее время офиса")
    void testCreateShiftPositiveByTM() throws Exception {
        Allure.step(
            "Вход ТМа в систему",
            () -> login(AuthRole.REGION_MANAGER)
        );

        String employeeId = testData.gp39Id();

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника за текущий месяц",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = new HashSet<>();

        for (JsonNode office : shiftsJson) {
            for (JsonNode shift : office.path("shifts")) {
                LocalDate date = LocalDate.parse(
                    shift.get("scheduledOn").asText()
                );
                busyDates.add(date);
            }
        }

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
            throw new IllegalStateException("Нет свободных дат для создания смены");
        }

        LocalDate freeDate = freeDates.getFirst();

        Map<String, Object> requestBody = Map.of(
            "employeeId", Long.parseLong(employeeId),
            "officeId", testData.officeIdByAdmin1(),
            "startOn", freeDate.toString(),
            "endOn", freeDate.toString(),
            "startAt", "09:00",
            "endAt", "18:00"
        );

        var response = Allure.step(
            "Создаем смену на дату " + freeDate,
            () -> post("/shifts", requestBody)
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
                    "Смена должна успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        JsonNode createdShift = json.get(0);

        Allure.step(
            "Проверяем тело ответа созданной смены", () -> {
                assertEquals(
                    Long.parseLong(employeeId),
                    createdShift.get("employeeId").asLong(),
                    "employeeId совпадает");
                assertEquals(
                    Long.parseLong(testData.officeIdByAdmin1()),
                    createdShift.get("officeId").asLong(),
                    "officeId совпадает");
                assertEquals(
                    freeDate.toString(),
                    createdShift.get("scheduledOn").asText(),
                    "scheduledOn совпадает");
                assertEquals(
                    "09:00:00",
                    createdShift.get("startAt").asText(),
                    "startAt совпадает");
                assertEquals("18:00:00", createdShift.get("endAt").asText(), "endAt совпадает");
            });

        long createdShiftId = createdShift
            .get("id")
            .asLong();

        Allure.step(
            "Удаляем созданные смены",
            () -> {
                var deleteResponse = delete("/shifts?id=" + createdShiftId);
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + deleteResponse.statusCode());
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T99")
    @DisplayName("[Positive] Создание нескольких смен сотруднику группы подмены (ТМ)")
    @Description("Получить свободные даты сотрудника и создать смены в рабочее время офиса")
    void testCreateShiftsPositiveByTM() throws Exception {
        Allure.step(
            "Вход ТМа в систему",
            () -> login(AuthRole.REGION_MANAGER)
        );

        String employeeId = testData.gp39Id();

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника за текущий месяц",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<LocalDate> busyDates = new HashSet<>();

        for (JsonNode office : shiftsJson) {
            for (JsonNode shift : office.path("shifts")) {
                LocalDate date = LocalDate.parse(
                    shift.get("scheduledOn").asText()
                );
                busyDates.add(date);
            }
        }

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
            "employeeId", Long.parseLong(employeeId),
            "officeId", testData.officeIdByAdmin1(),
            "startOn", startOn.toString(),
            "endOn", endOn.toString(),
            "startAt", "09:00",
            "endAt", "18:00"
        );

        var response = Allure.step(
            "Создаем смены",
            () -> post("/shifts", requestBody)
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
                    "Смены должны успешно создаться");
                Allure.addAttachment(
                    "Http status",
                    "text/plain",
                    "HTTP " + response.statusCode());
            }
        );
        JsonNode json = objectMapper.readTree(response.body());

        List<Long> createdShiftIds = new ArrayList<>();
        for (JsonNode createdShift : json) {
            Allure.step(
                "Проверяем тело ответа для даты " + createdShift.get("scheduledOn").asText(),
                () -> {
                    assertEquals(
                        Long.parseLong(employeeId),
                        createdShift.get("employeeId").asLong(),
                        "employeeId совпадает");
                    assertEquals(
                        Long.parseLong(testData.officeIdByAdmin1()),
                        createdShift.get("officeId").asLong(),
                        "officeId совпадает");
                    assertTrue(
                        rangeToUse.contains(LocalDate.parse(createdShift.get("scheduledOn")
                            .asText())), "scheduledOn в пределах запроса");
                    assertEquals(
                        "09:00:00",
                        createdShift.get("startAt").asText(),
                        "startAt совпадает");
                    assertEquals("18:00:00", createdShift.get("endAt").asText(), "endAt совпадает");
                });
            createdShiftIds.add(createdShift.get("id").asLong());
        }

        Allure.step(
            "Удаляем созданные смены", () -> {
                if (!createdShiftIds.isEmpty()) {
                    String idsParam = createdShiftIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                    var deleteResponse = delete("/shifts?id=" + idsParam);
                    Allure.addAttachment(
                        "Удаляем созданные смены",
                        "text/plain",
                        "HTTP " + deleteResponse.statusCode() + " (IDs: " + idsParam + ")"
                    );
                }
            });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T100")
    @DisplayName("[Positive] Создание двух смен в один день в разных офисах сотруднику группы подмены (ТМ)")
    @Description("Создание двух смен в один день: первая в офисе 1 с 09:00 до 12:00, вторая в офисе 2 с 13:00 до 18:00")
    void testCreateTwoShiftsSameDayByTM() throws Exception {
        Allure.step("Вход ТМа в систему", () -> login(AuthRole.REGION_MANAGER));

        String employeeId = testData.gp39Id();

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника за текущий месяц",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());
        Set<LocalDate> busyDates = new HashSet<>();
        for (JsonNode office : shiftsJson) {
            for (JsonNode shift : office.path("shifts")) {
                String dateStr = shift.path("scheduledOn").asText(null);
                if (dateStr != null) busyDates.add(LocalDate.parse(dateStr));
            }
        }

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(1);
        LocalDate freeDate = null;
        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
            DayOfWeek day = date.getDayOfWeek();
            boolean isWeekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            if (!busyDates.contains(date) && !isWeekend) {
                freeDate = date;
                break;
            }
        }
        if (freeDate == null)
            throw new IllegalStateException("Нет свободного дня для создания смен");

        List<Map<String, Object>> shiftsToCreate = List.of(
            Map.of(
                "employeeId", Long.parseLong(employeeId),
                "officeId", Long.parseLong(testData.officeIdByAdmin1()),
                "startOn", freeDate.toString(),
                "endOn", freeDate.toString(),
                "startAt", "09:00",
                "endAt", "12:00"
            ),
            Map.of(
                "employeeId", Long.parseLong(employeeId),
                "officeId", Long.parseLong(testData.officeIdByAdmin2()),
                "startOn", freeDate.toString(),
                "endOn", freeDate.toString(),
                "startAt", "13:00",
                "endAt", "18:00"
            )
        );

        List<Long> createdShiftIds = new ArrayList<>();
        String finalFreeDate = freeDate.toString();
        for (Map<String, Object> requestBody : shiftsToCreate) {
            var response = Allure.step(
                "Создаем смену: " + requestBody.get("startAt") + "–" + requestBody.get("endAt") + " в офисе " + requestBody.get(
                    "officeId"),
                () -> post("/shifts", requestBody)
            );

            Allure.addAttachment(
                "Request body",
                "application/json",
                requestBody.toString(),
                ".json");

            Allure.step(
                "Проверяем статус ответа",
                () -> assertEquals(201, response.statusCode(), "Смена успешно создалась"));

            JsonNode json = objectMapper.readTree(response.body());
            JsonNode createdShift = json.get(0);

            Allure.step(
                "Проверяем тело ответа", () -> {
                    assertEquals(
                        Long.parseLong(employeeId),
                        createdShift.get("employeeId").asLong(),
                        "employeeId совпадает");
                    assertEquals(
                        Long.parseLong(requestBody.get("officeId").toString()),
                        createdShift.get("officeId").asLong(),
                        "officeId совпадает");
                    assertEquals(
                        finalFreeDate,
                        createdShift.get("scheduledOn").asText(),
                        "scheduledOn совпадает");
                    assertEquals(
                        requestBody.get("startAt") + ":00",
                        createdShift.get("startAt").asText(),
                        "startAt совпадает");
                    assertEquals(
                        requestBody.get("endAt") + ":00",
                        createdShift.get("endAt").asText(),
                        "endAt совпадает");
                });

            createdShiftIds.add(createdShift.get("id").asLong());
        }

        if (!createdShiftIds.isEmpty()) {
            Allure.step(
                "Удаляем созданные смены", () -> {
                    String idsParam = createdShiftIds.stream()
                        .map(String::valueOf)
                        .collect(Collectors.joining(","));
                    var deleteResponse = delete("/shifts?id=" + idsParam);
                    Allure.addAttachment(
                        "Удаляем созданные смены",
                        "text/plain",
                        "HTTP " + deleteResponse.statusCode() + " (IDs: " + idsParam + ")");
                });
        }
    }

    @ParameterizedTest(name = "409: {2}")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T101")
    @DisplayName("[Negative] Создание двух смен в один день в одном офисе сотруднику")
    @Description("Нарушение бизнес правил -> 409")
    @ArgumentsSource(ScheduleTestDataProvider.CollisionShiftsIdProvider.class)
    void testCreateTwoShiftsInSameOfficeByTM(
        AuthRole role,
        String userId,
        String description
    ) throws Exception {
        Allure.step("Вход в систему", () -> login(role));

        String employeeId = userId;

        var shiftsResponse = Allure.step(
            "Получить смены сотрудника за текущий + следующий месяцы",
            () -> get("/shifts?employeeId=" + employeeId + "&from=2026-03-01&to=2026-04-30")
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());
        Set<LocalDate> busyDates = new HashSet<>();
        for (JsonNode office : shiftsJson) {
            for (JsonNode shift : office.path("shifts")) {
                String dateStr = shift.path("scheduledOn").asText(null);
                if (dateStr != null) busyDates.add(LocalDate.parse(dateStr));
            }
        }

        LocalDate start = LocalDate.now();
        LocalDate end = start.plusMonths(1);
        LocalDate freeDate = null;
        for (LocalDate date = start; date.isBefore(end); date = date.plusDays(1)) {
            DayOfWeek day = date.getDayOfWeek();
            boolean isWeekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            if (!busyDates.contains(date) && !isWeekend) {
                freeDate = date;
                break;
            }
        }
        if (freeDate == null)
            throw new IllegalStateException("Нет свободного дня для создания смен");

        Map<String, Object> firstShift = Map.of(
            "employeeId", Long.parseLong(employeeId),
            "officeId", Long.parseLong(testData.officeIdByAdmin1()),
            "startOn", freeDate.toString(),
            "endOn", freeDate.toString(),
            "startAt", "09:00",
            "endAt", "12:00"
        );

        var firstResponse = Allure.step(
            "Создаем первую смену 09:00–12:00",
            () -> post("/shifts", firstShift)
        );

        Allure.step(
            "Проверяем, что первая смена успешно создана",
            () -> assertEquals(201, firstResponse.statusCode())
        );

        JsonNode firstJson = objectMapper.readTree(firstResponse.body());
        long createdShiftId = firstJson.get(0).get("id").asLong();

        Map<String, Object> secondShift = Map.of(
            "employeeId", Long.parseLong(employeeId),
            "officeId", Long.parseLong(testData.officeIdByAdmin1()),
            "startOn", freeDate.toString(),
            "endOn", freeDate.toString(),
            "startAt", "13:00",
            "endAt", "18:00"
        );

        var secondResponse = Allure.step(
            "Пытаемся создать вторую смену 13:00–18:00 в том же офисе",
            () -> post("/shifts", secondShift)
        );

        Allure.step(
            "Проверяем получение 409 ошибки",
            () -> assertEquals(
                409,
                secondResponse.statusCode(),
                "В один день в одном офисе нельзя поставить две смены"
            )
        );

        Allure.step(
            "Удаляем первую созданную смену",
            () -> {
                var deleteResponse = delete("/shifts?id=" + createdShiftId);
                Allure.addAttachment(
                    "Delete status",
                    "text/plain",
                    "HTTP " + deleteResponse.statusCode()
                );
            }
        );
    }

    @ParameterizedTest(name = "{2} -> ожидается {1}")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("post /shifts")
    @Story("Security")
    @Tag("security")
    @TmsLink("ORNG-T102")
    @DisplayName("[Security] Права доступа")
    @Description("Проверить права доступа эндпоинта post /shifts")
    @ArgumentsSource(ScheduleTestDataProvider.PostShiftAccessProvider.class)
    void testCreateShiftAccess(
        AuthRole role,
        int expectedStatus,
        String description
    ) {

        Map<String, Object> requestBody = Map.of(
            "employeeId", Long.parseLong(testData.gp39Id()),
            "officeId", Long.parseLong(testData.officeIdByAdmin1()),
            "startOn", "2026-03-20",
            "endOn", "2026-03-20",
            "startAt", "09:00",
            "endAt", "18:00"
        );

        if (role != null) {
            Allure.step(
                "Вход в систему с ролью " + role,
                () -> login(role)
            );
            var response = Allure.step(
                "Отправляем POST /shifts",
                () -> post("/shifts", requestBody)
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
                "Отправляем POST /shifts",
                () -> postWithoutAuth("/shifts", requestBody)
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
    @Feature("post /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T103")
    @DisplayName("[Negative] Создание смены сотруднику, который не привязан к офису -> 403 (РО)")
    @Description("Нельзя выставлять смену сотруднику, который не привязан к офису")
    void testCreateShiftForEmployeeFromAnotherOffice() throws Exception {

        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var employees2Response = getWithUrl(
            officeBaseUrl,
            "/offices/" + testData.officeIdByAdmin2() + "/employees");
        var employees1Response = getWithUrl(
            officeBaseUrl,
            "/offices/" + testData.officeIdByAdmin1() + "/employees");

        JsonNode employees2Json = objectMapper.readTree(employees2Response.body());
        JsonNode employees1Json = objectMapper.readTree(employees1Response.body());

        Set<Long> office1EmployeeIds = new HashSet<>();
        employees1Json.forEach(id -> office1EmployeeIds.add(id.asLong()));

        Long employeeFromAnotherOffice = StreamSupport.stream(employees2Json.spliterator(), false)
            .map(JsonNode::asLong)
            .filter(id -> !office1EmployeeIds.contains(id))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Не найден сотрудник из другого офиса"));

        Allure.step("Id сотрудника, который не привязан к офису " + testData.officeIdByAdmin1() +
                    ": " + employeeFromAnotherOffice);

        Map<String, Object> requestBody = Map.of(
            "employeeId", employeeFromAnotherOffice,
            "officeId", Long.parseLong(testData.officeIdByAdmin1()),
            "startOn", "2026-03-23",
            "endOn", "2026-03-23",
            "startAt", "09:00",
            "endAt", "18:00"
        );

        var response = Allure.step(
            "Пытаемся создать смену сотруднику, который не привязан к офису",
            () -> post("/shifts", requestBody)
        );

        Allure.step(
            "Проверяем, что доступ запрещён",
            () -> assertEquals(
                403,
                response.statusCode(),
                "Нельзя выставлять смену сотруднику, который не привязан к офису"
            )
        );
    }

    @ParameterizedTest(name = "{2} -> ожидается {1}")
    @Severity(SeverityLevel.NORMAL)
    @Feature("post /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T104")
    @DisplayName("[Negative] Проверка валидации создания смен (РО)")
    @ArgumentsSource(ScheduleTestDataProvider.PostShiftValidationProvider.class)
    void testCreateShiftValidation(
        Map<String, Object> requestBody,
        int expectedStatus,
        String description
    ) {

        Allure.step(
            "Вход РО в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправляем POST /shifts",
            () -> post("/shifts", requestBody)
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

    @ParameterizedTest(name = "{2} -> ожидается {1}")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("delete /shifts")
    @Story("Security")
    @Tag("security")
    @TmsLink("ORNG-T105")
    @DisplayName("[Security] Права доступа")
    @Description("Проверить права доступа эндпоинта delete /shifts")
    @ArgumentsSource(ScheduleTestDataProvider.PostShiftAccessProvider.class)
    void testDeleteShiftAccess(
        AuthRole role,
        int expectedStatus,
        String description
    ) throws Exception {
        login(AuthRole.OFFICE_HEAD);
        var shiftsResponse = get("/shifts?officeId=" + testData.officeIdByAdmin1());
        logout();

        var shiftsJson = objectMapper.readTree(shiftsResponse.body());

        long shiftId = shiftsJson.get(0).get("shifts").get(0).get("id").asLong();

        if (role != null) {
            Allure.step(
                "Вход в систему с ролью " + role,
                () -> login(role)
            );
            var response = Allure.step(
                "Отправляем DELETE /shifts",
                () -> delete("/shifts?id=" + shiftId)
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
                "Отправляем DELETE /shifts",
                () -> deleteWithoutAuth("/shifts?id=" + shiftId)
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
    @Feature("delete /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T106")
    @DisplayName("[Negative] Удаление смены сотрудника гп РО -> 403")
    @Description("РО не может удалять смены сотрудника группы подмены")
    void testDeleteShiftSubstitutionGroupByOfficeHead() throws Exception {
        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var shiftsResponse = Allure.step(
            "Получаем смены сотрудника",
            () -> get("/shifts?employeeId=" + testData.gp39Id())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        if (shiftsJson.isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для теста"
            );
        }

        long shiftId = shiftsJson.get(0).get("shifts").get(0).get("id").asLong();

        Allure.step("Выбрана смена для удаления: " + shiftId);

        var response = Allure.step(
            "Отправляем DELETE /shifts",
            () -> delete("/shifts?id=" + shiftId)
        );
        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                403,
                response.statusCode()
            )
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("delete /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T107")
    @DisplayName("[Negative] Удаление смены линейного сотрудника ТМом -> 403")
    @Description("ТМ не может удалять смены линейного сотрудника")
    void testDeleteShiftLinearEmployeeByTM() throws Exception {
        Allure.step(
            "Вход в систему в роли ТМа",
            () -> login(AuthRole.REGION_MANAGER)
        );

        var shiftsResponse = Allure.step(
            "Получаем смены сотрудника",
            () -> get("/shifts?employeeId=" + testData.user01Id())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        if (shiftsJson.isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для теста"
            );
        }

        long shiftId = shiftsJson.get(0).get("shifts").get(0).get("id").asLong();

        Allure.step("Выбрана смена для удаления: " + shiftId);

        var response = Allure.step(
            "Отправляем DELETE /shifts",
            () -> delete("/shifts?id=" + shiftId)
        );
        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                403,
                response.statusCode()
            )
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("delete /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T108")
    @DisplayName("[Negative] Удаление несуществующей смены линейного сотрудника РО -> 404")
    void testDeleteInvalidIdShift() {
        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        long shiftId = 999999;

        Allure.step("Выбрана смена для удаления: " + shiftId);

        var response = Allure.step(
            "Отправляем DELETE /shifts",
            () -> delete("/shifts?id=" + shiftId)
        );
        Allure.step(
            "Проверяем статус ответа",
            () -> assertEquals(
                404,
                response.statusCode()
            )
        );
    }

    @ParameterizedTest(name = "{1}")
    @Severity(SeverityLevel.NORMAL)
    @Feature("delete /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T109")
    @DisplayName("[Negative] Проверка валидации id при удалении смен (РО)")
    @Description("DELETE /shifts должен возвращать 400 при невалидном id")
    @ArgumentsSource(ScheduleTestDataProvider.DeleteShiftInvalidIdProvider.class)
    void testDeleteShiftInvalidId(String invalidId, String description) {

        Allure.step(
            "Вход в систему",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправляем DELETE /shifts?id=" + invalidId,
            () -> delete("/shifts?id=" + invalidId)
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
    @Feature("get /shifts/updated-after")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T110")
    @DisplayName("[Positive] Получить смены обновленные после определённой даты (РО)")
    void testGetUpdatedShiftsSuccessByOfficeHead() throws Exception {

        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        String employeeId = testData.user01Id();
        String changedAfter = ZonedDateTime.now()
            .minusDays(2)
            .toInstant()
            .toString();

        var response = Allure.step(
            "Отправляем запрос",
            () -> get("/shifts/updated-after?employeeId=" +
                      employeeId +
                      "&changedAfter=" +
                      changedAfter)
        );

        Allure.step(
            "Проверяем статус ответа", () ->
                assertEquals(200, response.statusCode())
        );

        var json = objectMapper.readTree(response.body());

        assertTrue(json.isArray());

        for (JsonNode shift : json) {

            assertNotNull(shift.get("id"));
            assertEquals(employeeId, shift.get("employeeId").asText());

            assertNotNull(shift.get("officeId"));
            assertNotNull(shift.get("scheduledOn"));

            assertNotNull(shift.get("createdAt"));
            assertNotNull(shift.get("updatedAt"));

            assertNotNull(shift.get("deleted"));

            LocalTime startTime = LocalTime.parse(shift.get("startAt").asText());
            LocalTime endTime = LocalTime.parse(shift.get("endAt").asText());

            assertTrue(startTime.getHour() >= 0 && startTime.getHour() <= 23);
            assertTrue(startTime.getMinute() >= 0 && startTime.getMinute() <= 59);

            assertTrue(endTime.getHour() >= 0 && endTime.getHour() <= 23);
            assertTrue(endTime.getMinute() >= 0 && endTime.getMinute() <= 59);
        }

    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("get /shifts/updated-after")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T111")
    @DisplayName("[Positive] Получение обновлённых смен после изменения (E2E) (РО)")
    @Description("Создаём смену, обновляем её и проверяем, что она возвращается в /shifts/updated-after")
    void testGetUpdatedShiftsAfterUpdate() throws Exception {

        Allure.step(
            "Вход в систему в роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        Map<String, Object> requestBody = Map.of(
            "employeeId", Long.parseLong(testData.user01Id()),
            "officeId", Long.parseLong(testData.officeIdByAdmin1()),
            "startOn", "2027-04-20",
            "endOn", "2027-04-20",
            "startAt", "09:00",
            "endAt", "18:00"
        );

        var createResponse = Allure.step(
            "Создаём смену POST /shifts",
            () -> post("/shifts", requestBody)
        );

        assertEquals(201, createResponse.statusCode());

        JsonNode createdShift = objectMapper.readTree(createResponse.body()).get(0);

        long shiftId = createdShift.get("id").asLong();

        String changedAfter = ZonedDateTime.now().minusMinutes(1).toInstant().toString();

        Allure.step("Созданная смена id = " + shiftId);

        Map<String, Object> updateBody = Map.of(
            "startAt", "10:00",
            "endAt", "13:00"
        );

        var updateResponse = Allure.step(
            "Обновляем смену PUT /shifts",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        assertEquals(200, updateResponse.statusCode());

        Thread.sleep(1000);

        var response = Allure.step(
            "Получаем обновлённые смены",
            () -> get("/shifts/updated-after?employeeId=" +
                      testData.user01Id() +
                      "&changedAfter=" +
                      changedAfter)
        );

        assertEquals(200, response.statusCode());

        JsonNode shifts = objectMapper.readTree(response.body());

        boolean found = false;

        for (JsonNode shift : shifts) {
            if (shift.get("id").asLong() == shiftId) {
                found = true;
                assertEquals(testData.user01Id(), shift.get("employeeId").asText());
                assertEquals("10:00:00", shift.get("startAt").asText());
                assertEquals("13:00:00", shift.get("endAt").asText());
            }
        }

        assertTrue(found, "Обновлённая смена не найдена");

        Allure.step(
            "Удаляем созданную смену",
            () -> {
                var deleteResponse = delete("/shifts?id=" + shiftId);
                Allure.addAttachment(
                    "Delete status",
                    "text/plain",
                    "HTTP " + deleteResponse.statusCode()
                );
            }
        );
    }

}
