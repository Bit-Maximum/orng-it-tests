package plugin.autotests.shifts;

import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.stream.*;

import com.fasterxml.jackson.databind.*;
import io.qameta.allure.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

import static org.junit.jupiter.api.Assertions.*;

import plugin.autotests.*;
import plugin.autotests.auth.util.*;
import plugin.autotests.factory.*;
import plugin.autotests.util.*;
import plugin.orng.schedule.dto.*;

@SpringBootTest
@Epic("orng-schedule-service")
@Owner("Egorova Ksenia")
class ScheduleShiftsIT extends ScheduleBaseTestIT {

    @Autowired
    private ScheduleTestDataFactory scheduleTestDataFactory;

    @ParameterizedTest
    @Severity(SeverityLevel.CRITICAL)
    @Feature("get /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T51")
    @DisplayName("[Positive] Получение смен с фильтрацией (РО)")
    @Description("Успешное получение всех смен и смен с фильтрацией по параметрам (роль РО)")
    @ArgumentsSource(ScheduleTestDataProvider.ShiftFilterProvider.class)
    void testGetShiftsFiltering(
        String paramName,
        int expectedStatus,
        String description
    ) {

        Allure.addAttachment("Тестовый случай", description);
        Allure.addAttachment("Параметр", paramName);

        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        String url;
        Long filterOfficeId = null;
        List<Long> filterEmployeeIds = null;
        String filterFrom = null;
        String filterTo = null;
        String filterDate = null;
        String idsJoined = "";

        switch (paramName) {

            case "Without params":
                url = "/shifts";
                break;

            case "officeId":
                filterOfficeId =
                    scheduleTestDataFactory.getRandomOfficeId(testShifts);

                url = "/shifts?officeId=" + filterOfficeId;
                break;

            case "employeeId":

                filterEmployeeIds =
                    scheduleTestDataFactory.getRandomEmployeeId(testShifts);

                idsJoined = filterEmployeeIds.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

                url = "/shifts?employeeId=" + idsJoined;
                break;

            case "from":

                filterFrom =
                    scheduleTestDataFactory.getRandomDate(testShifts);

                url = "/shifts?from=" + filterFrom;
                break;

            case "to":

                filterTo =
                    scheduleTestDataFactory.getRandomDate(testShifts);

                url = "/shifts?to=" + filterTo;
                break;

            case "dateRange":

                filterDate =
                    scheduleTestDataFactory.getRandomDate(testShifts);

                url = "/shifts?from=" + filterDate + "&to=" + filterDate;
                break;

            case "combined":

                filterOfficeId =
                    scheduleTestDataFactory.getRandomOfficeId(testShifts);

                filterEmployeeIds =
                    scheduleTestDataFactory.getRandomEmployeeId(testShifts);
                idsJoined = filterEmployeeIds.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(","));

                url = "/shifts?officeId=" + filterOfficeId + "&employeeId=" + idsJoined;
                break;

            default:
                throw new IllegalStateException("Unknown param");
        }

        var response = Allure.step(
            "Отправить запрос",
            () -> get(url)
        );

        Allure.step(
            "Проверить статус ответа",
            () -> assertEquals(expectedStatus, response.statusCode())
        );

        JsonNode json = Allure.step(
            "Распарсить ответ",
            () -> objectMapper.readTree(response.body())
        );

        LocalDate dateFrom = (filterFrom != null) ? LocalDate.parse(filterFrom) : null;
        LocalDate dateTo = (filterTo != null) ? LocalDate.parse(filterTo) : null;
        List<Long> finalFilterIds = filterEmployeeIds;
        Long finalOfficeId = filterOfficeId;
        LocalDate finalDate = (filterDate != null) ? LocalDate.parse(filterDate) : null;

        Allure.step(
            "Проверяем Response", () -> {

                assertTrue(json.isArray());

                for (JsonNode employee : json) {

                    assertNotNull(employee.get("employeeId"));
                    long empId = employee.get("employeeId").asLong();
                    if (finalFilterIds != null) {
                        assertTrue(
                            finalFilterIds.contains(empId),
                            "Сотрудник " + empId + " не запрашивался в фильтре " + finalFilterIds);
                    }

                    JsonNode shifts = employee.get("shifts");

                    assertNotNull(shifts);
                    assertTrue(shifts.isArray());

                    for (JsonNode shift : shifts) {

                        validateShiftResponseDto(shift);

                        long employeeId =
                            employee.get("employeeId").asLong();

                        assertEquals(
                            employeeId,
                            shift.get("employeeId").asLong(),
                            "Id сотрудника в ShiftResponseDto (смене) должен совпадать с id сотрудника"
                        );

                        if (finalOfficeId != null) {
                            assertEquals(
                                finalOfficeId, shift.get("officeId").asLong(),
                                "Смена " + shift.get("id") + " принадлежит другому офису");
                        }

                        if (shift.has("scheduledOn")) {
                            LocalDate shiftDate = LocalDate.parse(shift.get("scheduledOn")
                                .asText());

                            if (dateFrom != null) {
                                assertFalse(
                                    shiftDate.isBefore(dateFrom),
                                    "Дата смены " + shiftDate + " раньше фильтра 'from' " + dateFrom);
                            }
                            if (dateTo != null) {
                                assertFalse(
                                    shiftDate.isAfter(dateTo),
                                    "Дата смены " + shiftDate + " позже фильтра 'to' " + dateTo);
                            }
                            if (finalDate != null) {
                                assertFalse(
                                    shiftDate.isBefore(finalDate),
                                    "Дата смены " + shiftDate + " раньше ожидаемой " + finalDate);

                                assertFalse(
                                    shiftDate.isAfter(finalDate),
                                    "Дата смены " + shiftDate + " позже ожидаемой " + finalDate);
                            }
                        }
                    }
                }
            });
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("get /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T52")
    @DisplayName("[Negative] Параметры: from > to -> 400 (РО)")
    @Description("Получение ошибки при вводе некорректных значений параметров (роль РО)")
    void testShiftsInvalidDateRange() {

        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправить запрос",
            () -> get("/shifts?from=2026-12-10&to=2026-01-01")
        );

        Allure.step(
            "Проверить статус ответа",
            () -> assertEquals(400, response.statusCode())
        );
    }

    @ParameterizedTest
    @Severity(SeverityLevel.NORMAL)
    @Feature("get /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T53")
    @DisplayName("[Negative] Проверка невалидных значений параметров -> 400 (РО)")
    @Description("Получение ошибки при вводе невалидных значений параметров в запрос (роль РО)")
    @CsvSource({
        "from,invalid",
        "to,invalid",
        "officeId,abc",
        "employeeId,abc"
    })
    void testShiftsInvalidParams(String param, String value) {

        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        String url = "/shifts?" + param + "=" + value;

        var response = Allure.step(
            "Отправить запрос",
            () -> get(url)
        );

        Allure.step(
            "Проверить статус ответа",
            () -> assertEquals(400, response.statusCode())
        );
    }

    @ParameterizedTest
    @Severity(SeverityLevel.NORMAL)
    @Feature("get /shifts")
    @Story("Security")
    @Tag("security")
    @TmsLink("ORNG-T54")
    @DisplayName("[Security] Проверка прав доступа GET /shifts")
    @Description("Проверить права доступа для эндпоинта")
    @ArgumentsSource(ScheduleTestDataProvider.ShiftAccessProvider.class)
    void testShiftsAccess(AuthRole role, int expectedStatus, String description) {

        Allure.addAttachment("Описание", description);

        if (role == null) {
            var response = Allure.step(
                "Отправить запрос",
                () -> getWithoutAuth("/shifts")
            );
            Allure.step(
                "Проверить статус ответа",
                () -> assertEquals(expectedStatus, response.statusCode())
            );
        } else {
            login(role);
            var response = Allure.step(
                "Отправить запрос",
                () -> get("/shifts")
            );
            Allure.step(
                "Проверить статус ответа",
                () -> assertEquals(expectedStatus, response.statusCode())
            );
        }
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T55")
    @DisplayName("[Positive] Обновление одной смены у линейного сотрудника (РО)")
    @Description("Обновление смены у линейного сотрудника")
    void testUpdateShiftSuccess() throws Exception {

        Allure.step(
            "Вход в систему от роли РО",
            () -> login(AuthRole.OFFICE_HEAD));

        var officeResponse = Allure.step(
            "Получаем офис РО", () ->
                getWithUrl(
                    officeBaseUrl,
                    "/offices/by-head/" + testData.officeIdByAdmin1()));

        var officeJson = objectMapper.readTree(officeResponse.body());

        String headId = officeJson.get("headId").asText();

        if (!headId.equals(testData.officeIdByAdmin1())) {
            throw new IllegalStateException(
                "Ожидаемый headId " + testData.officeIdByAdmin1() +
                " не совпал с полученным: " + headId
            );
        }

        var shiftsResponse = Allure.step(
            "Получить смены по офису",
            () -> get("/shifts?officeId=" + officeJson.get("id").asText())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<Long> employeeIds = new HashSet<>();

        for (JsonNode employee : shiftsJson) {
            employeeIds.add(employee.get("employeeId").asLong());
        }

        String idsParam = employeeIds
            .stream()
            .map(String::valueOf)
            .reduce((a, b) -> a + "," + b)
            .orElseThrow();

        var employeesResponse = Allure.step(
            "Получить сотрудников, у которых есть смены в офисе РО", () ->
                getWithUrl(
                    employeeBaseUrl,
                    "/employees?id=" + idsParam + "&size=" + employeeIds.size())
        );

        JsonNode employeesJson = objectMapper.readTree(employeesResponse.body());

        List<Long> linearEmployeeIds = new ArrayList<>();

        Allure.step(
            "Ищем линейных сотрудников", () -> {

                for (JsonNode employee : employeesJson.path("content")) {

                    boolean substitutionGroup =
                        employee.path("substitutionGroup").asBoolean(false);

                    if (!substitutionGroup) {
                        linearEmployeeIds.add(employee.get("id").asLong());
                    }
                }
            });

        if (linearEmployeeIds.isEmpty()) {
            throw new IllegalStateException(
                "Не найдено линейных сотрудников"
            );
        }

        long employeeToUpdate =
            linearEmployeeIds.get(new Random().nextInt(linearEmployeeIds.size()));

        Allure.step("Выбран линейный сотрудник: " + employeeToUpdate);

        List<Long> shiftIds =
            scheduleTestDataFactory.getAnyShiftIdForEmployee(
                shiftsJson,
                employeeToUpdate,
                true
            );

        if (shiftIds.isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для обновления"
            );
        }

        long shiftId = shiftIds.getFirst();

        JsonNode shiftNode = null;

        for (JsonNode employee : shiftsJson) {

            if (employee.get("employeeId").asLong() == employeeToUpdate) {

                for (JsonNode shift : employee.get("shifts")) {

                    if (shift.get("id").asLong() == shiftId) {
                        shiftNode = shift;
                        break;
                    }
                }
            }
        }

        if (shiftNode == null) {
            throw new IllegalStateException(
                "Не удалось найти смену " + shiftId
            );
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        LocalTime originalStart =
            LocalTime.parse(shiftNode.get("startAt").asText());

        LocalTime originalEnd =
            LocalTime.parse(shiftNode.get("endAt").asText());

        LocalTime newStart = originalStart.plusMinutes(30);
        LocalTime newEnd = originalEnd.minusMinutes(30);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart.format(formatter),
            "endAt", newEnd.format(formatter)
        );

        var updateResponse = Allure.step(
            "Обновляем смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем статус",
            () -> assertEquals(200, updateResponse.statusCode()));

        JsonNode updatedShift =
            objectMapper.readTree(updateResponse.body()).get(0);

        Allure.step(
            "Проверяем изменения", () -> {

                assertEquals(
                    newStart.format(formatter) + ":00",
                    updatedShift.get("startAt").asText()
                );

                assertEquals(
                    newEnd.format(formatter) + ":00",
                    updatedShift.get("endAt").asText()
                );
            });

        Allure.step(
            "Возвращаем исходное состояние", () -> {

                Map<String, Object> restoreBody = Map.of(
                    "startAt", originalStart.format(formatter),
                    "endAt", originalEnd.format(formatter)
                );

                var restoreResponse = put("/shifts?id=" + shiftId, restoreBody);

                assertEquals(200, restoreResponse.statusCode());
            });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T56")
    @DisplayName("[Positive] Обновление одной смены у сотрудника группы подмены (ТМ)")
    @Description("Обновление смены у сотрудника группы подмены")
    void testUpdateShiftSuccessRM() throws Exception {

        Allure.step(
            "Вход в систему в роли ТМа",
            () -> login(AuthRole.REGION_MANAGER));

        var employeeResponse = Allure.step(
            "Получаем regionId ТМа", () ->
                getWithUrl(
                    employeeBaseUrl,
                    "/employees/by-user/" + testData.regionManager1Id()));

        var employeeJson = objectMapper.readTree(employeeResponse.body());

        String userId = employeeJson.get("userId").asText();

        if (!userId.equals(testData.regionManager1Id())) {
            throw new IllegalStateException(
                "Ожидаемый userId " + testData.regionManager1Id() +
                " не совпал с полученным: " + userId
            );
        }

        var scheduleResponse = Allure.step(
            "Получить расписание по региону",
            () -> get("/schedules/by-region/" + employeeJson.get("regionId").asText() + "?year=" +
                      testData.year() + "&month=" + testData.month())
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());

        Set<Long> employeeIds = new HashSet<>();

        JsonNode data = scheduleJson.get("data");

        data.fields().forEachRemaining(entry -> {
            for (JsonNode employee : entry.getValue()) {
                long id = employee.get("id").asLong();
                if (id != testData.gpWithCollisionsId() &&
                    !employee.get("shifts").isEmpty()) {
                    employeeIds.add(id);
                }
            }
        });

        List<Long> listEmployeeIds = new ArrayList<>(employeeIds);

        long employeeToUpdate =
            listEmployeeIds.get(new Random().nextInt(listEmployeeIds.size()));

        Allure.step("Выбран сотрудник группы подмены: " + employeeToUpdate);

        Allure.step(
            "Проверяем, что сотрудник из группы подмены", () -> {

                boolean substitutionGroup = false;

                for (JsonNode employees : scheduleJson.get("data")) {
                    for (JsonNode employee : employees) {

                        if (employee.get("id").asLong() == employeeToUpdate) {
                            substitutionGroup =
                                employee.get("substitutionGroup").asBoolean();
                            break;
                        }
                    }
                }

                assertTrue(
                    substitutionGroup,
                    "Сотрудник должен быть из группы подмены (substitutionGroup=true)"
                );
            });

        List<Long> shiftIds =
            scheduleTestDataFactory.getShiftIdsFromScheduleResponse(
                scheduleJson,
                employeeToUpdate,
                true
            );

        if (shiftIds.isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для обновления"
            );
        }

        long shiftId = shiftIds.getFirst();

        JsonNode shiftNode = StreamSupport.stream(
                Spliterators.spliteratorUnknownSize(
                    scheduleJson.path("data").fields(), Spliterator.ORDERED),
                false)
            .flatMap(entry -> StreamSupport.stream(entry.getValue().spliterator(), false))
            .filter(e -> e.path("id").asLong() == employeeToUpdate)
            .flatMap(e -> StreamSupport.stream(e.path("shifts").spliterator(), false))
            .filter(s -> s.path("id").asLong() == shiftId
                         && s.path("employeeId").asLong() == employeeToUpdate)
            .findFirst()
            .orElseThrow(() ->
                new IllegalStateException("Не удалось найти смену " + shiftId)
            );

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime originalStart =
            LocalTime.parse(shiftNode.get("startAt").asText());

        LocalTime originalEnd =
            LocalTime.parse(shiftNode.get("endAt").asText());

        LocalTime newStart = originalStart.plusMinutes(30);
        LocalTime newEnd = originalEnd.minusMinutes(30);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart.format(formatter),
            "endAt", newEnd.format(formatter)
        );

        var updateResponse = Allure.step(
            "Обновляем смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем статус",
            () -> assertEquals(200, updateResponse.statusCode()));

        JsonNode updatedShift =
            objectMapper.readTree(updateResponse.body()).get(0);

        Allure.step(
            "Проверяем изменения", () -> {

                assertEquals(
                    newStart.format(formatter) + ":00",
                    updatedShift.get("startAt").asText()
                );

                assertEquals(
                    newEnd.format(formatter) + ":00",
                    updatedShift.get("endAt").asText()
                );
            });

        Allure.step(
            "Возвращаем исходное состояние", () -> {

                Map<String, Object> restoreBody = Map.of(
                    "startAt", originalStart.format(formatter),
                    "endAt", originalEnd.format(formatter)
                );

                var restoreResponse = put("/shifts?id=" + shiftId, restoreBody);

                assertEquals(200, restoreResponse.statusCode());
            });
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T57")
    @DisplayName("[Negative] Линейный сотрудник не может обновлять смены -> 403")
    @Description("Проверка, что линейный сотрудник не может обновлять смены")
    void testUpdateShiftForbiddenForLinearEmployee() throws Exception {
        login(AuthRole.OFFICE_HEAD);
        var shiftsResponse = Allure.step(
            "Получаем смены сотрудника (РО)",
            () -> get("/shifts?employeeId=" + testData.user01Id())
        );
        logout();

        Allure.step(
            "Вход в систему в роли линейного сотрудника",
            () -> login(AuthRole.USER)
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());
        if (shiftsJson.path(0).path("shifts").isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для теста"
            );
        }

        long shiftId = shiftsJson.get(0).get("shifts").get(0).get("id").asLong();
        Allure.step("Выбрана смена для обновления: " + shiftId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime originalStart =
            LocalTime.parse(shiftsJson.get(0).get("shifts").get(0).get("startAt").asText());

        LocalTime originalEnd =
            LocalTime.parse(shiftsJson.get(0).get("shifts").get(0).get("endAt").asText());

        LocalTime newStart = originalStart.plusMinutes(30);
        LocalTime newEnd = originalEnd.minusMinutes(30);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart.format(formatter),
            "endAt", newEnd.format(formatter)
        );

        var updateResponse = Allure.step(
            "Пытаемся обновить смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем, что доступ запрещен",
            () -> {
                assertEquals(
                    403,
                    updateResponse.statusCode(),
                    "Линейный сотрудник не должен иметь права обновлять смены"
                );
                Allure.addAttachment(
                    "Response",
                    "application/json",
                    updateResponse.body().toString(),
                    ".json");
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T58")
    @DisplayName("[Negative] Сотрудник группы подмены не может обновлять смены -> 403")
    @Description("Проверка, что сотрудник группы подмены не может обновлять смены")
    void testUpdateShiftForbiddenForSubstitutionGroup() throws Exception {
        login(AuthRole.REGION_MANAGER);
        var shiftsResponse = Allure.step(
            "Получаем смены сотрудника (ТМ)",
            () -> get("/shifts?employeeId=" + testData.gp39Id())
        );
        logout();

        Allure.step(
            "Вход в систему в роли сотрудника группы подмены",
            () -> login(AuthRole.GP)
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        if (shiftsJson.path(0).path("shifts").isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для теста"
            );
        }

        JsonNode firstShift = shiftsJson.get(0).get("shifts").get(0);
        long shiftId = firstShift.get("id").asLong();

        Allure.step("Выбрана смена для обновления: " + shiftId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime originalStart =
            LocalTime.parse(firstShift.get("startAt").asText());

        LocalTime originalEnd =
            LocalTime.parse(firstShift.get("endAt").asText());

        LocalTime newStart = originalStart.plusMinutes(30);
        LocalTime newEnd = originalEnd.minusMinutes(30);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart.format(formatter),
            "endAt", newEnd.format(formatter)
        );

        var updateResponse = Allure.step(
            "Пытаемся обновить смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем, что доступ запрещен",
            () -> assertEquals(
                403,
                updateResponse.statusCode(),
                "Сотрудник группы подмены не должен иметь права обновлять смены"
            )
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T59")
    @DisplayName("[Positive] Обновление нескольких смен у сотрудника группы подмены (ТМ)")
    @Description("Обновление нескольких смен у сотрудника группы подмены")
    void testUpdateShiftsSuccessRM() throws Exception {

        Allure.step(
            "Вход в систему в роли ТМа",
            () -> login(AuthRole.REGION_MANAGER));

        var employeeResponse = Allure.step(
            "Получаем regionId ТМа",
            () -> getWithUrl(
                employeeBaseUrl,
                "/employees/by-user/" + testData.regionManager1Id())
        );

        var employeeJson = objectMapper.readTree(employeeResponse.body());
        String userId = employeeJson.get("userId").asText();

        if (!userId.equals(testData.regionManager1Id())) {
            throw new IllegalStateException(
                "Ожидаемый userId " + testData.regionManager1Id() +
                " не совпал с полученным: " + userId
            );
        }

        var scheduleResponse = Allure.step(
            "Получить расписание по региону",
            () -> get("/schedules/by-region/" + employeeJson.get("regionId").asText() +
                      "?year=" + testData.year() +
                      "&month=" + testData.month())
        );

        JsonNode scheduleJson = objectMapper.readTree(scheduleResponse.body());
        List<Long> employeeIds = new ArrayList<>();

        JsonNode data = scheduleJson.get("data");

        data.fields().forEachRemaining(entry -> {
            for (JsonNode employee : entry.getValue()) {
                long id = employee.get("id").asLong();
                if (id != testData.gpWithCollisionsId() &&
                    employee.get("shifts").size() >= 2) {
                    employeeIds.add(id);
                }
            }
        });

        if (employeeIds.isEmpty()) {
            throw new IllegalStateException("Нет доступных сотрудников для обновления");
        }

        long employeeToUpdate = employeeIds.get(new Random().nextInt(employeeIds.size()));
        Allure.step("Выбран сотрудник группы подмены: " + employeeToUpdate);

        Allure.step(
            "Проверяем, что сотрудник из группы подмены", () -> {
                boolean substitutionGroup = false;
                for (JsonNode employees : scheduleJson.get("data")) {
                    for (JsonNode employee : employees) {
                        if (employee.get("id").asLong() == employeeToUpdate) {
                            substitutionGroup = employee.get("substitutionGroup").asBoolean();
                            break;
                        }
                    }
                }
                assertTrue(
                    substitutionGroup,
                    "Сотрудник должен быть из группы подмены (substitutionGroup=true)");
            });

        List<Long> shiftIds = scheduleTestDataFactory.getShiftIdsFromScheduleResponse(
            scheduleJson,
            employeeToUpdate,
            false
        );

        if (shiftIds.isEmpty()) {
            throw new IllegalStateException("У сотрудника нет смен для обновления");
        }

        Map<Long, Map<String, String>> originalTimes = new HashMap<>();

        for (Long shiftId : shiftIds) {
            JsonNode employeeNode = StreamSupport.stream(
                    Spliterators.spliteratorUnknownSize(
                        scheduleJson.path("data").fields(),
                        Spliterator.ORDERED),
                    false)
                .flatMap(entry -> StreamSupport.stream(entry.getValue().spliterator(), false))
                .filter(e -> e.path("id").asLong() == employeeToUpdate)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Не удалось найти сотрудника " + employeeToUpdate));

            JsonNode shiftsArray = employeeNode.path("shifts");

            JsonNode shiftNode = StreamSupport.stream(shiftsArray.spliterator(), false)
                .filter(s -> s.path("id").asLong() == shiftId
                             && s.path("employeeId").asLong() == employeeToUpdate)
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Не удалось найти смену " + shiftId));

            originalTimes.put(
                shiftId,
                Map.of(
                    "startAt", shiftNode.path("startAt").asText(),
                    "endAt", shiftNode.path("endAt").asText()
                )
            );
        }

        Map<String, Object> updateBody = Map.of(
            "startAt", "10:00",
            "endAt", "11:00"
        );

        String shiftIdsParam = shiftIds.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));

        var updateResponse = Allure.step(
            "Обновляем несколько смен сотрудника одним PUT",
            () -> put("/shifts?id=" + shiftIdsParam, updateBody)
        );
        assertEquals(200, updateResponse.statusCode());

        JsonNode updatedShifts = objectMapper.readTree(updateResponse.body());
        Allure.step(
            "Проверяем изменения всех смен", () -> {
                for (JsonNode updatedShift : updatedShifts) {
                    assertEquals("10:00:00", updatedShift.get("startAt").asText());
                    assertEquals("11:00:00", updatedShift.get("endAt").asText());
                }
            });

        Allure.step(
            "Возвращаем, как было", () -> {
                for (Map.Entry<Long, Map<String, String>> entry : originalTimes.entrySet()) {
                    long shiftId = entry.getKey();
                    Allure.step(
                        "Обновляем смену: " + shiftId, () -> {
                            Map<String, String> times = entry.getValue();

                            Map<String, Object> restoreBody = Map.of(
                                "startAt", times.get("startAt"),
                                "endAt", times.get("endAt")
                            );

                            var restoreResponse = put("/shifts?id=" + shiftId, restoreBody);
                            assertEquals(200, restoreResponse.statusCode());
                        }
                    );
                }
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T60")
    @DisplayName("[Positive] Обновление нескольких смен у линейного сотрудника (РО)")
    @Description("Обновление нескольких смен у линейного сотрудника")
    void testUpdateShiftsSuccess() throws Exception {

        Allure.step(
            "Вход в систему от роли РО",
            () -> login(AuthRole.OFFICE_HEAD));

        var officeResponse = Allure.step(
            "Получаем офис РО",
            () -> getWithUrl(
                officeBaseUrl,
                "/offices/by-head/" + testData.officeIdByAdmin1())
        );

        var officeJson = objectMapper.readTree(officeResponse.body());
        String headId = officeJson.get("headId").asText();

        if (!headId.equals(testData.officeIdByAdmin1())) {
            throw new IllegalStateException(
                "Ожидаемый headId " + testData.officeIdByAdmin1() +
                " не совпал с полученным: " + headId
            );
        }

        var shiftsResponse = Allure.step(
            "Получить смены по офису",
            () -> get("/shifts?officeId=" + officeJson.get("id").asText())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        Set<Long> employeeIds = new HashSet<>();
        for (JsonNode employee : shiftsJson) {
            employeeIds.add(employee.get("employeeId").asLong());
        }

        String idsParam = employeeIds.stream()
            .map(String::valueOf)
            .reduce((a, b) -> a + "," + b)
            .orElseThrow();

        var employeesResponse = Allure.step(
            "Получить сотрудников, у которых есть смены в офисе РО",
            () -> getWithUrl(
                employeeBaseUrl,
                "/employees?id=" + idsParam + "&size=" + employeeIds.size())
        );

        JsonNode employeesJson = objectMapper.readTree(employeesResponse.body());

        List<Long> linearEmployeeIds = new ArrayList<>();
        Allure.step(
            "Ищем линейных сотрудников", () -> {
                for (JsonNode employee : employeesJson.path("content")) {
                    boolean substitutionGroup = employee.path("substitutionGroup").asBoolean(false);
                    if (!substitutionGroup) {
                        linearEmployeeIds.add(employee.get("id").asLong());
                    }
                }
            });

        if (linearEmployeeIds.isEmpty()) {
            throw new IllegalStateException("Не найдено линейных сотрудников");
        }

        long employeeToUpdate = linearEmployeeIds.get(new Random().nextInt(linearEmployeeIds.size()));
        Allure.step("Выбран линейный сотрудник: " + employeeToUpdate);

        List<Long> shiftIds = scheduleTestDataFactory.getAnyShiftIdForEmployee(
            shiftsJson,
            employeeToUpdate,
            false);

        if (shiftIds.isEmpty()) {
            throw new IllegalStateException("У сотрудника нет смен для обновления");
        }

        Map<Long, Map<String, String>> originalTimes = new HashMap<>();
        for (JsonNode employee : shiftsJson) {
            if (employee.get("employeeId").asLong() == employeeToUpdate) {
                for (JsonNode shift : employee.get("shifts")) {
                    long shiftId = shift.get("id").asLong();
                    if (shiftIds.contains(shiftId)) {
                        originalTimes.put(
                            shiftId, Map.of(
                                "startAt", shift.get("startAt").asText(),
                                "endAt", shift.get("endAt").asText()
                            ));
                    }
                }
            }
        }

        String fixedStart = "10:00";
        String fixedEnd = "11:00";
        Map<String, Object> updateBody = Map.of(
            "startAt", fixedStart,
            "endAt", fixedEnd
        );

        String shiftIdsParam = shiftIds.stream()
            .map(String::valueOf)
            .collect(Collectors.joining(","));

        var updateResponse = Allure.step(
            "Обновляем выбранные смены сотрудника одним PUT",
            () -> put("/shifts?id=" + shiftIdsParam, updateBody)
        );

        assertEquals(200, updateResponse.statusCode());

        JsonNode updatedShifts = objectMapper.readTree(updateResponse.body());
        Allure.step(
            "Проверяем изменения всех смен", () -> {
                for (JsonNode updatedShift : updatedShifts) {
                    assertEquals(fixedStart + ":00", updatedShift.get("startAt").asText());
                    assertEquals(fixedEnd + ":00", updatedShift.get("endAt").asText());
                }
            });

        Allure.step(
            "Возвращаем, как было", () -> {
                for (Map.Entry<Long, Map<String, String>> entry : originalTimes.entrySet()) {
                    long shiftId = entry.getKey();
                    Allure.step(
                        "Обновление смены: " + shiftId, () -> {
                            Map<String, String> times = entry.getValue();

                            Map<String, Object> restoreBody = Map.of(
                                "startAt", times.get("startAt"),
                                "endAt", times.get("endAt")
                            );

                            var restoreResponse = put("/shifts?id=" + shiftId, restoreBody);
                            assertEquals(200, restoreResponse.statusCode());
                        }
                    );
                }
            }
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T61")
    @DisplayName("[Negative] РО не может обновлять смены сотрудника группы подмены -> 403")
    @Description("Проверка, что у РО не хватает прав на обновление смены сотруднику группы подмены")
    void testUpdateShiftSubstitutionGroupForbiddenOfficeHead() throws Exception {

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

        JsonNode firstShift = shiftsJson.get(0).get("shifts").get(0);
        Allure.step("Выбрана смена для обновления: " + shiftId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime originalStart =
            LocalTime.parse(firstShift.get("startAt").asText());

        LocalTime originalEnd =
            LocalTime.parse(firstShift.get("endAt").asText());

        LocalTime newStart = originalStart.plusMinutes(30);
        LocalTime newEnd = originalEnd.minusMinutes(30);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart.format(formatter),
            "endAt", newEnd.format(formatter)
        );

        var updateResponse = Allure.step(
            "Пытаемся обновить смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем, что доступ запрещен",
            () -> assertEquals(
                403,
                updateResponse.statusCode(),
                "РО не должен обновлять смены сотрудника подмены"
            )
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T62")
    @DisplayName("[Negative] ТМ не может обновлять смены линейного сотрудника -> 403")
    @Description("Проверка, что у ТМа не хватает прав на обновление смены линейному сотруднику")
    void testUpdateShiftLinearForbiddenTM() throws Exception {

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

        Allure.step("Выбрана смена для обновления: " + shiftId);

        JsonNode firstShift = shiftsJson.get(0).get("shifts").get(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        LocalTime originalStart =
            LocalTime.parse(firstShift.get("startAt").asText());

        LocalTime originalEnd =
            LocalTime.parse(firstShift.get("endAt").asText());

        LocalTime newStart = originalStart.plusMinutes(30);
        LocalTime newEnd = originalEnd.minusMinutes(30);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart.format(formatter),
            "endAt", newEnd.format(formatter)
        );

        var updateResponse = Allure.step(
            "Пытаемся обновить смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем, что доступ запрещен",
            () -> assertEquals(
                403,
                updateResponse.statusCode(),
                "ТМ не должен обновлять смены линейного сотрудника"
            )
        );
    }

    @ParameterizedTest(name = "400: {2}")
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T63")
    @DisplayName("[Negative] Отправить запросы с невалидным значением параметра (РО) -> 400")
    @Description("Проверить на ошибки валидации")
    @ArgumentsSource(ScheduleTestDataProvider.InvalidShiftTimeProvider.class)
    void testUpdateShiftInvalidTime(
        Object startAt,
        Object endAt,
        String description
    ) throws Exception {

        Allure.step(
            "Вход в систему от роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var officeResponse = Allure.step(
            "Получаем офис РО",
            () -> getWithUrl(
                officeBaseUrl,
                "/offices/by-head/" + testData.officeIdByAdmin1()
            )
        );

        JsonNode officeJson = objectMapper.readTree(officeResponse.body());

        var shiftsResponse = Allure.step(
            "Получить смены по офису",
            () -> get("/shifts?officeId=" + officeJson.get("id").asText())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        long shiftId = shiftsJson
            .get(0)
            .get("shifts")
            .get(0)
            .get("id")
            .asLong();

        Map<String, Object> updateBody = new HashMap<>();
        updateBody.put("startAt", startAt);
        updateBody.put("endAt", endAt);

        var response = Allure.step(
            "Отправляем PUT /shifts с невалидным временем (" + description + ")",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.addAttachment(
            "Request body for put ",
            "application/json",
            updateBody.toString(),
            ".json");

        Allure.step(
            "Проверяем, что статус ответа 400",
            () -> {
                assertEquals(
                    400,
                    response.statusCode(),
                    "Ожидался статус 400 для startAt=" + startAt + ", endAt=" + endAt
                );
                Allure.addAttachment(
                    "Response",
                    "application/json",
                    response.body().toString(),
                    ".json");
            }
        );
    }

    @ParameterizedTest(name = "404: {2}")
    @Severity(SeverityLevel.NORMAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T64")
    @DisplayName("[Negative] Проверка обработки несуществующих id смен")
    @Description("Проверка обработки несуществующих id смен")
    @ArgumentsSource(ScheduleTestDataProvider.InvalidShiftIdProvider.class)
    void testUpdateShiftNotFound(
        String ids,
        int expectedStatus,
        String description
    ) throws Exception {

        Allure.step(
            "Вход в систему от роли РО",
            () -> login(AuthRole.OFFICE_HEAD)
        );

        var officeResponse = Allure.step(
            "Получаем офис РО",
            () -> getWithUrl(
                officeBaseUrl,
                "/offices/by-head/" + testData.officeIdByAdmin1()
            )
        );

        JsonNode officeJson = objectMapper.readTree(officeResponse.body());

        var shiftsResponse = Allure.step(
            "Получить смены по офису",
            () -> get("/shifts?officeId=" + officeJson.get("id").asText())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        long validShiftId = shiftsJson
            .get(0)
            .get("shifts")
            .get(0)
            .get("id")
            .asLong();

        String shiftIds = ids.replace("VALID_ID", String.valueOf(validShiftId));

        Map<String, Object> updateBody = Map.of(
            "startAt", "10:00",
            "endAt", "11:00"
        );

        var response = Allure.step(
            "Отправляем PUT /shifts (" + description + ")",
            () -> put("/shifts?id=" + shiftIds, updateBody)
        );

        Allure.addAttachment(
            "Request body for put ",
            "application/json",
            updateBody.toString(),
            ".json");

        Allure.step(
            "Проверяем статус ответа",
            () -> {
                assertEquals(
                    expectedStatus,
                    response.statusCode()
                );
                Allure.addAttachment(
                    "Response",
                    "application/json",
                    response.body().toString(),
                    ".json");
            }
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("put /shifts")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T65")
    @DisplayName("При обновлении смены возникла коллизия со сменой в другом офисе -> 409 (ТМ)")
    @Description("При обновлении смены возникла коллизия со сменой в другом офисе -> 409")
    void testUpdateShiftWithCollisionsTM() throws Exception {

        Allure.step(
            "Вход в систему в роли ТМа",
            () -> login(AuthRole.REGION_MANAGER)
        );

        var shiftsResponse = Allure.step(
            "Получаем смены сотрудника",
            () -> get("/shifts?employeeId=" + testData.gpWithCollisionsId())
        );

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());

        if (shiftsJson.isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для теста"
            );
        }

        JsonNode shiftsArray = shiftsJson.get(0).get("shifts");

        Map<String, List<JsonNode>> shiftsByDate = new HashMap<>();

        for (JsonNode shift : shiftsArray) {
            String date = shift.path("scheduledOn").asText();
            shiftsByDate.computeIfAbsent(date, k -> new ArrayList<>()).add(shift);
        }

        List<JsonNode> collisionPair = shiftsByDate.values().stream()
            .filter(list -> list.size() > 1)
            .filter(list -> list.stream()
                                .map(s -> s.path("officeId").asLong())
                                .distinct()
                                .count() > 1)
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Не найдено смен с коллизиями"));

        JsonNode shiftToUpdate = collisionPair.get(0);
        JsonNode collisionShift = collisionPair.get(1);

        long shiftId = shiftToUpdate.path("id").asLong();

        Allure.step("Выбрана смена с коллизией: " + shiftId);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        String newStart = "10:00";

        LocalTime collisionEnd =
            LocalTime.parse(collisionShift.path("endAt").asText());

        String newEnd = collisionEnd.format(formatter);

        Map<String, Object> updateBody = Map.of(
            "startAt", newStart,
            "endAt", newEnd
        );

        var updateResponse = Allure.step(
            "Пытаемся обновить смену",
            () -> put("/shifts?id=" + shiftId, updateBody)
        );

        Allure.addAttachment(
            "Request body for put ",
            "application/json",
            updateBody.toString(),
            ".json");

        Allure.step(
            "Проверяем, что доступ запрещен",
            () -> assertEquals(
                409,
                updateResponse.statusCode()
            )
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("put /shifts")
    @Story("Security")
    @Tag("security")
    @TmsLink("ORNG-T66")
    @DisplayName("[Negative] Запрос без авторизации -> 401")
    @Description("Проверить права доступа для эндпоинта")
    void testUpdateShiftWithoutAuth() throws Exception {
        login(AuthRole.OFFICE_HEAD);
        var shiftsResponse = Allure.step(
            "Получаем смены сотрудника (РО)",
            () -> get("/shifts?employeeId=" + testData.user01Id())
        );
        logout();

        JsonNode shiftsJson = objectMapper.readTree(shiftsResponse.body());
        if (shiftsJson.path(0).path("shifts").isEmpty()) {
            throw new IllegalStateException(
                "У сотрудника нет смен для теста"
            );
        }

        long shiftId = shiftsJson.get(0).get("shifts").get(0).get("id").asLong();
        Allure.step("Выбрана смена для обновления: " + shiftId);

        Map<String, Object> updateBody = Map.of(
            "startAt", "10:00",
            "endAt", "11:00"
        );

        var updateResponse = Allure.step(
            "Пытаемся обновить смену",
            () -> putWithoutAuth("/shifts?id=" + shiftId, updateBody)
        );

        Allure.step(
            "Проверяем, что доступ запрещен",
            () -> {
                assertEquals(
                    401,
                    updateResponse.statusCode(),
                    "Сотрудник без авторизации не должен иметь права обновлять смены"
                );
            }
        );
    }

    private void validateShiftResponseDto(JsonNode shift) {
        assertNotNull(shift.get("id"));
        assertNotNull(shift.get("officeId"));
        assertNotNull(shift.get("employeeId"));
        assertNotNull(shift.get("scheduledOn"));
        assertNotNull(shift.get("startAt"));
        assertNotNull(shift.get("endAt"));
    }

}
