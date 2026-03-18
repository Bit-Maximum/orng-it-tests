package plugin.autotests;

import java.net.*;
import java.nio.charset.*;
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

import plugin.autotests.auth.util.*;
import plugin.autotests.util.*;

@SpringBootTest
@Epic("orng-employee-service")
@Owner("Egorova Ksenia")
class EmployeeIT extends EmployeeBaseTestIT {

    @Autowired
    private EmployeeTestDataFactory employeeTestDataFactory;

    @Test
    @Severity(SeverityLevel.MINOR)
    @Feature("/statuses")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T1")
    @DisplayName("[Positive] Получение списка статусов (РО)")
    @Description("Успешное получение списка существующих статусов (роль РО)")
    void testGetStatuses() {
        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправить запрос GET /statuses", () ->
                get("/statuses")
        );

        Allure.step(
            "Проверить статус ответа", () ->
                assertEquals(200, response.statusCode())
        );

        var json = Allure.step(
            "Распарсить ответ", () ->
                objectMapper.readTree(response.body())
        );

        Allure.step(
            "Проверяем Response", () -> {
                assertTrue(json.isArray());
                assertFalse(json.isEmpty());

                var status = json.get(0);
                assertTrue(status.hasNonNull("id"));
                assertTrue(status.hasNonNull("code"));
                assertTrue(status.hasNonNull("name"));
            }
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("/positions")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T14")
    @DisplayName("[Positive] Получение списка всех должностей (РО)")
    @Description("Успешное получение списка всех должностей (роль РО)")
    void testGetAllPositions() {
        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправить запрос GET /positions", () ->
                get("/positions")
        );

        Allure.step(
            "Проверить статус ответа", () ->
                assertEquals(200, response.statusCode())
        );

        var json = Allure.step(
            "Распарсить ответ", () ->
                objectMapper.readTree(response.body())
        );

        Allure.step(
            "Проверяем Response", () -> {
                assertTrue(json.isArray());
                assertFalse(json.isEmpty());

                var position = json.get(0);
                assertTrue(position.hasNonNull("id"));
                assertTrue(position.hasNonNull("code"));
                assertTrue(position.hasNonNull("name"));
            }
        );
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @Feature("/positions")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T15")
    @DisplayName("[Positive] Получение должностей по списку id (РО)")
    @Description("Успешное получение списка должностей по id (роль РО)")
    void testGetPositionsWithId() {
        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        List<Long> ids = Allure.step(
            "Подбор тестовых id", () ->
                employeeTestDataFactory.getRandomPositionIds(testPositions)
        );

        var response = Allure.step(
            "Отправить запрос GET /positions с id: " + ids, () ->
                get("/positions?id=" + ids.stream()
                    .map(String::valueOf)
                    .collect(Collectors.joining(",")))
        );

        Allure.step(
            "Проверить статус ответа", () ->
                assertEquals(200, response.statusCode())
        );

        var json = Allure.step(
            "Распарсить ответ", () ->
                objectMapper.readTree(response.body())
        );

        Allure.step(
            "Проверяем Response", () -> {
                assertTrue(json.isArray());
                List<Long> responseIds = new ArrayList<>();
                for (JsonNode position : json) {

                    assertTrue(position.hasNonNull("id"));
                    assertTrue(position.hasNonNull("code"));
                    assertTrue(position.hasNonNull("name"));

                    assertFalse(position.get("code").asText().isEmpty());
                    assertFalse(position.get("name").asText().isEmpty());

                    responseIds.add(position.get("id").asLong());
                }

                Set<Long> expectedSet = new HashSet<>(ids);
                Set<Long> actualSet = new HashSet<>(responseIds);

                assertEquals(
                    expectedSet,
                    actualSet,
                    "Список полученных ID не совпадает с запрошенным"
                );

                assertEquals(
                    responseIds.size(),
                    actualSet.size(),
                    "В ответе присутствуют дубли ID"
                );

                Allure.addAttachment("Запрошенные ID", expectedSet.toString());
                Allure.addAttachment("Полученные ID", actualSet.toString());
                Allure.addAttachment("Полный ответ", response.body());
            }
        );
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @Feature("/employees")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T16")
    @DisplayName("[Positive] Получение списка сотрудников без параметров (роль РО)")
    @Description("Успешное получение списка всех существующих сотрудников, по умолчанию пагинация (page = 0, size = 20)")
    void testGetEmployeesWithoutParams() {
        Allure.step(
            "Вход в систему от роли РО", () ->
                login(AuthRole.OFFICE_HEAD)
        );

        var response = Allure.step(
            "Отправить запрос GET /employees", () ->
                get("/employees")
        );

        Allure.step(
            "Проверить статус ответа", () ->
                assertEquals(200, response.statusCode())
        );

        var json = Allure.step(
            "Распарсить ответ", () ->
                objectMapper.readTree(response.body())
        );

        Allure.step(
            "Проверяем Response", () -> {
                validatePageInfoDto(json);
                var content = json.get("content");

                if (!content.isEmpty()) {
                    for (int i = 0; i < content.size(); i++) {
                        validateEmployeeResponseDto(content.get(i));
                    }
                }
            }
        );
    }

    @ParameterizedTest
    @Severity(SeverityLevel.CRITICAL)
    @Feature("/employees")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T17")
    @DisplayName("[Positive] Фильтрация сотрудников по параметрам (роль РО)")
    @Description("Тестирование различных параметров фильтрации, по умолчанию пагинация (page = 0, size = 20)")
    @ArgumentsSource(EmployeeTestDataProvider.EmployeeFilterProvider.class)
    void testEmployeesFiltering(
        String paramName,
        int expectedStatus,
        String description
    ) {
        Allure.addAttachment("Тестовый случай", description);
        Allure.addAttachment("Параметр", paramName);

        login(AuthRole.OFFICE_HEAD);

        List<String> params = employeeTestDataFactory.getRandomEmployeeData(
            testEmployees.get("content"),
            paramName
        );
        String paramValues = String.join(",", params);

        String url;
        if ("fullName".equals(paramName)) {
            String encoded = URLEncoder.encode(paramValues, StandardCharsets.UTF_8);
            url = "/employees?" + paramName + "=" + encoded;
        } else {
            url = "/employees?" + paramName + "=" + paramValues;
        }

        var response = Allure.step(
            "Отправить запрос с параметром " + paramName,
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

        Allure.step(
            "Проверяем Response", () -> {

                validatePageInfoDto(json);

                JsonNode content = json.get("content");

                assertNotNull(content, "content отсутствует в ответе");
                assertFalse(
                    content.isEmpty(),
                    "Фильтр вернул пустой список при наличии валидных значений");

                Set<String> expectedSet = params.stream()
                    .map(String::trim)
                    .collect(Collectors.toSet());

                Set<String> actualValues = new HashSet<>();

                for (JsonNode employee : content) {

                    validateEmployeeResponseDto(employee);

                    String actualValue;

                    switch (paramName) {

                        case "positionId":
                            actualValue = employee.get("position")
                                .get("id")
                                .asText();
                            break;

                        case "fullName":
                            String fullName = employee.get("fullName").asText();

                            boolean matches = expectedSet.stream()
                                .anyMatch(expected ->
                                    fullName.toLowerCase()
                                        .contains(expected.toLowerCase())
                                );

                            assertTrue(
                                matches,
                                String.format(
                                    "ФИО '%s' не содержит ни одного из ожидаемых значений %s",
                                    fullName, expectedSet
                                ));
                            continue;

                        default:
                            actualValue = employee.get(paramName).asText();
                    }

                    actualValues.add(actualValue);

                    assertTrue(
                        expectedSet.contains(actualValue),
                        String.format(
                            "Значение %s = %s не входит в список ожидаемых %s",
                            paramName, actualValue, expectedSet
                        )
                    );
                }

                assertTrue(
                    expectedSet.containsAll(actualValues),
                    String.format(
                        "Ответ содержит значения, которых не было в запросе. Expected: %s, Actual: %s",
                        expectedSet,
                        actualValues
                    )
                );
            });
    }

    @ParameterizedTest
    @Severity(SeverityLevel.CRITICAL)
    @Feature("/employees")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T47")
    @DisplayName("[Positive] Проверка пагинации сотрудников (РО)")
    @Description("Проверка валидных параметров page и size эндпоинта get /employees")
    @ArgumentsSource(EmployeeTestDataProvider.ValidPaginationProvider.class)
    void testEmployeesPagination(
        String paramName,
        int expectedStatus,
        String description
    ) {
        Allure.addAttachment("Тестовый случай", description);
        Allure.addAttachment("Параметр", paramName);

        login(AuthRole.OFFICE_HEAD);

        Integer page = null;
        Integer size = null;

        switch (description) {
            case "Стандартная пагинация":
                break;
            case "Первая страница":
                page = 0;
                break;
            case "Последняя страница":
                int totalPages = testEmployees.get("page").get("totalPages").asInt();
                page = totalPages - 1;
                break;
            case "Несуществующая страница":
                page = 999;
                break;
            case "Стандартный размер страницы":
                size = employeeTestDataFactory.DEFAULT_SIZE;
                break;
            case "Маленький размер страницы (меньше стандартного)":
                size = employeeTestDataFactory
                    .getRandomCount(employeeTestDataFactory.DEFAULT_SIZE - 1);
                break;
            case "Большой размер страницы (больше стандартного)":
                size = employeeTestDataFactory.LARGE_SIZE;
                break;
            case "Страница первая, а размер страницы равен количеству записей о сотрудниках":
                page = 0;
                size = testEmployees.get("page").get("totalElements").asInt();
                break;
        }

        String url;
        if (page != null && size == null) {
            url = "/employees?page=" + page;
        } else if (size != null && page == null) {
            url = "/employees?size=" + size;
        } else if (size != null) {
            url = "/employees?size=" + size + "&page=" + page;
        } else {
            url = "/employees";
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

        final Integer finalPage = page;
        final Integer finalSize = size;

        Allure.step(
            "Проверяем Response", () -> {

                validatePageInfoDto(json);

                JsonNode content = json.get("content");

                Allure.step(
                    "Проверяем пагинацию", () -> {
                        if (finalSize != null) {
                            assertEquals(
                                finalSize,
                                json.get("page").get("size").asInt(),
                                "Size в ответе и запросе не совпадают"
                            );
                        }
                        if (finalPage != null) {
                            assertEquals(
                                finalPage,
                                json.get("page").get("number").asInt(),
                                "Page в ответе и запросе не совпадают"
                            );
                        }
                        assertTrue(
                            json.get("page").get("totalElements").asInt() >= content.size()
                        );

                        int sizeForAssert = json.get("page").get("size").asInt();
                        int totalElements = json.get("page").get("totalElements").asInt();

                        int expectedTotalPages =
                            (int) Math.ceil((double) totalElements / sizeForAssert);

                        assertEquals(
                            expectedTotalPages,
                            json.get("page").get("totalPages").asInt(),
                            String.format(
                                "Некорректный totalPages. Expected: %s, Actual: %s",
                                expectedTotalPages,
                                json.get("page").get("totalPages").asInt()
                            )
                        );
                    });

            }
        );

    }

    @ParameterizedTest
    @Severity(SeverityLevel.NORMAL)
    @Feature("/employees")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T48")
    @DisplayName("[Negative] Проверка пагинации сотрудников (РО) -> 400")
    @Description("Проверка невалидных значений параметров page и size, получение 400 ошибки")
    @ArgumentsSource(EmployeeTestDataProvider.InvalidPaginationProvider.class)
    void testEmployeesInvalidPagination(
        String paramName,
        Object paramValues,
        int expectedStatus,
        String description
    ) {
        Allure.addAttachment("Тестовый случай", description);
        Allure.addAttachment("Параметр", paramName);

        login(AuthRole.OFFICE_HEAD);

        String url = "/employees?" + paramName + "=" + paramValues;

        var response = Allure.step(
            "Отправить запрос",
            () -> get(url)
        );

        Allure.step(
            "Проверить статус ответа",
            () -> assertEquals(expectedStatus, response.statusCode())
        );

    }

    @ParameterizedTest
    @Severity(SeverityLevel.CRITICAL)
    @Feature("/employees")
    @Story("Positive")
    @Tag("positive")
    @TmsLink("ORNG-T49")
    @DisplayName("[Positive] Получение сотрудников группы подмены/линейных сотрудников (РО)")
    @Description("Успешная фильтрация по параметру substitutionGroup")
    @ArgumentsSource(EmployeeTestDataProvider.EmployeeValidSubstitutionGroupProvider.class)
    void testValidSubstitutionGroup(
        String paramValues,
        int expectedStatus,
        String description
    ) {
        Allure.addAttachment("Тестовый случай", description);
        Allure.addAttachment("Параметр", "substitutionGroup");

        login(AuthRole.OFFICE_HEAD);

        var response = Allure.step(
            "Отправить запрос с параметром substitutionGroup",
            () -> get("/employees?substitutionGroup=" + paramValues)
        );

        Allure.step(
            "Проверить статус ответа",
            () -> assertEquals(expectedStatus, response.statusCode())
        );

        JsonNode json = Allure.step(
            "Распарсить ответ",
            () -> objectMapper.readTree(response.body())
        );

        Allure.step(
            "Проверяем Response", () -> {
                validatePageInfoDto(json);

                JsonNode content = json.get("content");

                assertNotNull(content, "content отсутствует в ответе");
                for (JsonNode employee : content) {
                    validateEmployeeResponseDto(employee);
                    JsonNode substitutionGroup = employee.get("substitutionGroup");
                    assertNotNull(
                        substitutionGroup,
                        "У сотрудника отсутствует поле substitutionGroup");

                    Boolean actualValue = substitutionGroup.asBoolean();
                    Boolean expectedValue = "true".equals(paramValues) || "1".equals(paramValues);
                    assertEquals(
                        expectedValue, actualValue,
                        String.format(
                            "Ожидалось substitutionGroup=%s, но получено %s",
                            expectedValue, actualValue));
                }

            }
        );
    }

    @ParameterizedTest
    @Severity(SeverityLevel.CRITICAL)
    @Feature("/employees")
    @Story("Negative")
    @Tag("negative")
    @TmsLink("ORNG-T50")
    @DisplayName("[Negative] Невалидные значения параметра substitutionGroup в запросе (РО) -> 400")
    @Description("Получение ошибки 400 при невалидном значении параметра substitutionGroup")
    @ArgumentsSource(EmployeeTestDataProvider.EmployeeInvalidSubstitutionGroupProvider.class)
    void testInvalidSubstitutionGroup(
        Object paramValues,
        int expectedStatus,
        String description
    ) {
        Allure.addAttachment("Тестовый случай", description);
        Allure.addAttachment("Параметр", "substitutionGroup");

        login(AuthRole.OFFICE_HEAD);

        var response = Allure.step(
            "Отправить запрос с параметром substitutionGroup",
            () -> get("/employees?substitutionGroup=" + paramValues)
        );

        Allure.step(
            "Проверить статус ответа",
            () -> assertEquals(expectedStatus, response.statusCode())
        );
    }

    private void validatePageInfoDto(JsonNode json) {
        Allure.step(
            "Проверить структуру ответа с пагинацией", () -> {
                assertTrue(json.has("content"), "Ответ должен содержать поле 'content'");
                assertTrue(json.get("content").isArray(), "Поле 'content' должно быть массивом");

                assertTrue(json.has("page"), "Ответ должен содержать поле 'page'");

                JsonNode page = json.get("page");
                assertTrue(page.has("size"), "page должен содержать поле 'size'");
                assertTrue(page.has("number"), "page должен содержать поле 'number'");
                assertTrue(page.has("totalElements"), "page должен содержать поле 'totalElements'");
                assertTrue(page.has("totalPages"), "page должен содержать поле 'totalPages'");

                assertTrue(page.get("size").isInt(), "size должен быть числом");
                assertTrue(page.get("number").isInt(), "number должен быть числом");
                assertTrue(page.get("totalElements").isInt(), "totalElements должен быть числом");
                assertTrue(page.get("totalPages").isInt(), "totalPages должен быть числом");
            });
    }

    private void validateEmployeeResponseDto(JsonNode employee) {
        Allure.step(
            "Проверить структуру объекта сотрудника", () -> {
                assertTrue(employee.has("id"), "Сотрудник должен содержать поле 'id'");
                assertTrue(
                    employee.get("id").isIntegralNumber(),
                    "id должен быть числом (integer)");

                assertTrue(employee.has("userId"), "Сотрудник должен содержать поле 'userId'");
                assertTrue(
                    employee.get("userId").isIntegralNumber(),
                    "userId должен быть числом (integer)");

                assertTrue(employee.has("cityId"), "Сотрудник должен содержать поле 'cityId'");
                assertTrue(
                    employee.get("cityId").isIntegralNumber(),
                    "cityId должен быть числом (integer)");

                assertTrue(employee.has("regionId"), "Сотрудник должен содержать поле 'regionId'");
                assertTrue(
                    employee.get("regionId").isIntegralNumber(),
                    "regionId должен быть числом (integer)");

                assertTrue(employee.has("code"), "Сотрудник должен содержать поле 'code'");
                assertTrue(employee.get("code").isTextual(), "code должен быть строкой");

                assertTrue(employee.has("fullName"), "Сотрудник должен содержать поле 'fullName'");
                assertTrue(employee.get("fullName").isTextual(), "fullName должен быть строкой");

                assertTrue(employee.has("email"), "Сотрудник должен содержать поле 'email'");
                assertTrue(employee.get("email").isTextual(), "email должен быть строкой");

                assertTrue(employee.has("phone"), "Сотрудник должен содержать поле 'phone'");
                assertTrue(employee.get("phone").isTextual(), "phone должен быть строкой");

                assertTrue(employee.has("position"), "Сотрудник должен содержать поле 'position'");
                JsonNode position = employee.get("position");
                assertTrue(position.has("id"), "Должность должна содержать 'id'");
                assertTrue(
                    position.get("id").isIntegralNumber(),
                    "id должности должен быть числом");
                assertTrue(position.has("code"), "Должность должна содержать 'code'");
                assertTrue(position.get("code").isTextual(), "code должности должен быть строкой");
                assertTrue(position.has("name"), "Должность должна содержать 'name'");
                assertTrue(position.get("name").isTextual(), "name должности должен быть строкой");

                assertTrue(employee.has("status"), "Сотрудник должен содержать поле 'status'");
                JsonNode status = employee.get("status");
                assertTrue(status.has("id"), "Статус должен содержать 'id'");
                assertTrue(status.get("id").isIntegralNumber(), "id статуса должен быть числом");
                assertTrue(status.has("code"), "Статус должен содержать 'code'");
                assertTrue(status.get("code").isTextual(), "code статуса должен быть строкой");
                assertTrue(status.has("name"), "Статус должен содержать 'name'");
                assertTrue(status.get("name").isTextual(), "name статуса должен быть строкой");

                assertTrue(
                    employee.has("workingNorm"),
                    "Сотрудник должен содержать поле 'workingNorm'");
                JsonNode workingNorm = employee.get("workingNorm");
                assertTrue(workingNorm.has("id"), "Норма должна содержать 'id'");
                assertTrue(workingNorm.get("id").isIntegralNumber(), "id нормы должен быть числом");
                assertTrue(workingNorm.has("code"), "Норма должна содержать 'code'");
                assertTrue(workingNorm.get("code").isTextual(), "code нормы должен быть строкой");
                assertTrue(workingNorm.has("name"), "Норма должна содержать 'name'");
                assertTrue(workingNorm.get("name").isTextual(), "name нормы должен быть строкой");
                assertTrue(
                    workingNorm.has("weeklyMinutes"),
                    "Норма должна содержать 'weeklyMinutes'");
                assertTrue(
                    workingNorm.get("weeklyMinutes").isIntegralNumber(),
                    "weeklyMinutes должен быть числом (integer)");

                assertTrue(
                    employee.has("substitutionGroup"),
                    "Сотрудник должен содержать поле 'substitutionGroup'");
                assertTrue(
                    employee.get("substitutionGroup").isBoolean(),
                    "substitutionGroup должен быть boolean");

                assertTrue(employee.has("hiredAt"), "Сотрудник должен содержать поле 'hiredAt'");
                assertTrue(
                    employee.get("hiredAt").isTextual(),
                    "hiredAt должен быть строкой (date)");

                if (employee.has("firedAt") && !employee.get("firedAt").isNull()) {
                    assertTrue(
                        employee.get("firedAt").isTextual(),
                        "firedAt должен быть строкой (date)");
                }
            }
        );
    }

}
