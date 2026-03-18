package plugin.autotests.util;

import java.io.*;
import java.util.*;

import com.fasterxml.jackson.databind.*;
import io.qameta.allure.*;
import lombok.*;
import org.springframework.stereotype.*;

import plugin.autotests.*;

@Component
public class EmployeeTestDataFactory {

    private static final Random random = new Random();

    public int DEFAULT_SIZE = 20;

    public int LARGE_SIZE = 100;

    public int getRandomCount(int max) {
        return random.nextInt(max) + 1;
    }

    public List<Long> getRandomPositionIds(JsonNode positions) {
        List<Long> allIds = new ArrayList<>();

        for (JsonNode node : positions) {
            allIds.add(node.get("id").asLong());
        }

        if (allIds.isEmpty()) {
            throw new IllegalStateException("Список должностей пуст");
        }

        int count = getRandomCount(allIds.size());

        Collections.shuffle(allIds);
        return allIds.subList(0, count);
    }

    public List<String> getRandomEmployeeData(JsonNode employees, String paramName) {
        Set<String> data = new HashSet<>();

        Allure.step(
            "Получить случайные тестовые данные", () -> {

                for (JsonNode employee : employees) {
                    switch (paramName) {

                        case "id":
                        case "cityId":
                        case "regionId":
                        case "fullName":
                            if (employee.hasNonNull(paramName)) {
                                data.add(employee.get(paramName).asText());
                            }
                            break;

                        case "positionId":
                            if (employee.has("position")
                                && employee.get("position").hasNonNull("id")) {
                                data.add(
                                    employee.get("position")
                                        .get("id")
                                        .asText()
                                );
                            }
                            break;
                    }
                }

                if (data.isEmpty()) {
                    throw new IllegalStateException(
                        "Не удалось получить данные для параметра: " + paramName
                    );
                }
            });

        List<String> shuffled = new ArrayList<>(data);
        Collections.shuffle(shuffled);

        if ("fullName".equals(paramName) || "cityId".equals(paramName)
            || "regionId".equals(paramName) || "positionId".equals(paramName)) {
            return shuffled.subList(0, 1);
        } else {
            return shuffled.subList(0, getRandomCount(shuffled.size()));
        }
    }

    public enum EmployeeFilterParams {
        VALID_ID_FILTER("id", 200, "Фильтр по существующим ID"),
        VALID_FULLNAME_FILTER("fullName", 200, "Поиск по части ФИО"),
        VALID_CITY_FILTER("cityId", 200, "Фильтр по существующему городу"),
        VALID_REGION_FILTER("regionId", 200, "Фильтр по существующему региону"),
        VALID_POSITION_FILTER("positionId", 200, "Фильтр по существующей должности");

        private final String paramName;

        private final int expectedStatus;

        private final String description;

        EmployeeFilterParams(
            String paramName,
            int expectedStatus,
            String description
        ) {
            this.paramName = paramName;
            this.expectedStatus = expectedStatus;
            this.description = description;
        }

        public String getParamName() {
            return paramName;
        }

        public int getExpectedStatus() {
            return expectedStatus;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum PaginationValidParams {
        DEFAULT_PAGE("page", 200, "Стандартная пагинация"),
        FIRST_PAGE("page", 200, "Первая страница"),
        LATEST_PAGE("page", 200, "Последняя страница"),
        INVALID_PAGE("page", 200, "Несуществующая страница"),
        DEFAULT_SIZE("size", 200, "Стандартный размер страницы"),
        SMALL_SIZE("size", 200, "Маленький размер страницы (меньше стандартного)"),
        LARGE_SIZE("size", 200, "Большой размер страницы (больше стандартного)"),
        VALID_PAGINATION(
            "page, size",
            200,
            "Страница первая, а размер страницы равен количеству записей о сотрудниках");

        private final String paramName;

        private final int expectedStatus;

        private final String description;

        PaginationValidParams(
            String paramName,
            int expectedStatus,
            String description
        ) {
            this.paramName = paramName;
            this.expectedStatus = expectedStatus;
            this.description = description;
        }

        public String getParamName() {
            return paramName;
        }

        public int getExpectedStatus() {
            return expectedStatus;
        }

        public String getDescription() {
            return description;
        }

    }

    public enum PaginationInvalidParams {
        NEGATIVE_PAGE("page", -1, 400, "Отрицательный номер страницы"),
        NEGATIVE_SIZE("size", -10, 400, "Отрицательный размер страницы"),
        INVALID_SIZE_TYPE("size", "abc", 400, "Некорректное значение параметра size (String)"),
        INVALID_PAGE_TYPE("page", "abc", 400, "Некорректное значение параметра page (String)"),
        BOOLEAN_PAGE_TYPE("page", true, 400, "Некорректное значение параметра page (Boolean)"),
        ZERO_SIZE("size", 0, 400, "Нулевой размер страницы");

        private final String paramName;

        private final Object paramValue;

        private final int expectedStatus;

        private final String description;

        PaginationInvalidParams(
            String paramName,
            Object paramValue,
            int expectedStatus,
            String description
        ) {
            this.paramName = paramName;
            this.paramValue = paramValue;
            this.expectedStatus = expectedStatus;
            this.description = description;
        }

        public String getParamName() {
            return paramName;
        }

        public Object getParamValue() {
            return paramValue;
        }

        public int getExpectedStatus() {
            return expectedStatus;
        }

        public String getDescription() {
            return description;
        }
    }

    @Getter
    public enum EmployeeValidSubstitutionGroup {
        SUBSTITUTION_GROUP_TRUE("true", 200, "Сотрудники группы подмены"),
        SUBSTITUTION_GROUP_FALSE("false", 200, "Линейные сотрудники"),
        ZERO_SUBSTITUTION_GROUP("0", 200, "Линейные сотрудники (0 = false)"),
        ONE_SUBSTITUTION_GROUP("1", 200, "Сотрудники группы подмены (1 = true)");

        private final String paramValues;

        private final int expectedStatus;

        private final String description;

        EmployeeValidSubstitutionGroup(
            String paramValues,
            int expectedStatus,
            String description
        ) {
            this.paramValues = paramValues;
            this.expectedStatus = expectedStatus;
            this.description = description;
        }

    }

    @Getter
    public enum EmployeeInvalidSubstitutionGroup {
        INT_SUBSTITUTION_GROUP_TYPE(
            12,
            400,
            "Невалидное значение параметра (число, исключая 0 и 1)"),
        STRING_SUBSTITUTION_GROUP_TYPE("abc", 400, "Невалидное значение параметра (строка)"),
        NULL_SUBSTITUTION_GROUP_TYPE(null, 400, "Невалидное значение параметра (null)");

        private final Object paramValues;

        private final int expectedStatus;

        private final String description;

        EmployeeInvalidSubstitutionGroup(
            Object paramValues,
            int expectedStatus,
            String description
        ) {
            this.paramValues = paramValues;
            this.expectedStatus = expectedStatus;
            this.description = description;
        }

    }

}
