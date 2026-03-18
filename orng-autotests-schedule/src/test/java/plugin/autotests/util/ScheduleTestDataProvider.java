package plugin.autotests.util;

import java.util.*;
import java.util.stream.*;

import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.params.provider.*;

import plugin.autotests.auth.util.*;
import plugin.autotests.factory.*;

public class ScheduleTestDataProvider {

    private static CommonTestDataFactory data() {
        return TestDataProvider.getInstance();
    }

    public static class ShiftFilterProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(
            ExtensionContext context
        ) {

            return Stream.of(

                Arguments.of("Without params", 200, "Получение всех смен"),

                Arguments.of(
                    "officeId", 200,
                    "Фильтр по существующему офису"),

                Arguments.of(
                    "employeeId", 200,
                    "Фильтр по одному/нескольким существующим сотрудникам"),

                Arguments.of(
                    "from", 200,
                    "Фильтр по дате начала"),

                Arguments.of(
                    "to", 200,
                    "Фильтр по дате окончания"),

                Arguments.of(
                    "dateRange", 200,
                    "Фильтр по диапазону дат"),

                Arguments.of(
                    "combined", 200,
                    "Комбинированный фильтр")
            );
        }

    }

    public static class ShiftAccessProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(
            ExtensionContext context
        ) {
            return Stream.of(
                Arguments.of(AuthRole.OFFICE_HEAD, 200, "Вход с правами РО"),
                Arguments.of(AuthRole.USER, 403, "Вход с правами линейного сотрудника"),
                Arguments.of(
                    AuthRole.REGION_MANAGER,
                    200,
                    "Вход с правами территориального менеджера"),
                Arguments.of(AuthRole.GP, 403, "Вход с правами сотрудника группы подмены"),
                Arguments.of(null, 401, "Без авторизации")
            );
        }

    }

    public static class InvalidShiftTimeProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(
                Arguments.of("10:00", "10:00", "startAt = endAt"),
                Arguments.of("12:00", "11:00", "startAt > endAt"),
                Arguments.of("abc", "11:00", "Буквы в startAt"),
                Arguments.of("10:00", "xyz", "Буквы в endAt"),
                Arguments.of("", "11:00", "Пустая строка в startAt"),
                Arguments.of("10:00", null, "Пустая строка в endAt"),
                Arguments.of("25:00", "26:00", "Некорректный формат часы > 24"),
                Arguments.of("10-00", "11-00", "Некорректный формат (время через дефис)"),
                Arguments.of(
                    "10:00",
                    "23:00",
                    "Конец рабочего дня сотрудника превышает конец рабочего дня в офисе")
            );
        }

    }

    public static class InvalidShiftIdProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(
                Arguments.of("999999", 404, "несуществующий id смены"),
                Arguments.of("999999,888888", 404, "несколько несуществующих id смен"),
                Arguments.of("VALID_ID,999999", 404, "часть id существует, часть нет")
            );
        }

    }

    public static class CollisionShiftsIdProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(
                Arguments.of(
                    AuthRole.OFFICE_HEAD,
                    data().user01Id(),
                    "РО - линейному сотруднику"),
                Arguments.of(
                    AuthRole.REGION_MANAGER,
                    data().gp39Id(),
                    "ТМ - сотруднику группы подмены")
            );
        }

    }

    public static class PostShiftAccessProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(
            ExtensionContext context
        ) {
            return Stream.of(
                Arguments.of(AuthRole.USER, 403, "Вход с правами линейного сотрудника"),
                Arguments.of(AuthRole.GP, 403, "Вход с правами сотрудника группы подмены"),
                Arguments.of(null, 401, "Без авторизации")
            );
        }

    }

    public static class PostShiftValidationProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {

            return Stream.of(
                Arguments.of(
                    Map.of(
                        "employeeId", data().user01Id(),
                        "officeId", data().officeIdByAdmin1(),
                        "startOn", "2026-01-20",
                        "endOn", "2026-01-10",
                        "startAt", "09:00",
                        "endAt", "18:00"
                    ),
                    400,
                    "Дата начала позже даты конца"
                ),
                Arguments.of(
                    Map.of(),
                    400,
                    "Пустое тело запроса"
                ),
                Arguments.of(
                    Map.of(
                        "employeeId", "abc",
                        "officeId", "xyz",
                        "startOn", "2026-01-15",
                        "endOn", "2026-01-16",
                        "startAt", "09:00",
                        "endAt", "18:00"
                    ),
                    400,
                    "Невалидные типы данных"
                ),
                Arguments.of(
                    Map.of(
                        "employeeId", data().user01Id(),
                        "officeId", data().officeIdByAdmin1(),
                        "startOn", "2026-01-18",
                        "endOn", "2026-01-18",
                        "startAt", "09:00",
                        "endAt", "18:00"
                    ),
                    400,
                    "Дата приходится на воскресенье"
                ),
                Arguments.of(
                    Map.of(
                        "employeeId", data().user01Id(),
                        "officeId", data().officeIdByAdmin1(),
                        "startOn", "2026-01-15",
                        "endOn", "2026-01-15",
                        "startAt", "09:00",
                        "endAt", "23:00"
                    ),
                    400,
                    "Конец смены позже рабочего времени"
                )
            );
        }

    }

    public static class PostAbsenceValidationProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {

            return Stream.of(
                Arguments.of(
                    Map.of(
                        "employeeId", data().user01Id(),
                        "absenceTypeId", 1,
                        "startOn", "2026-01-20",
                        "endOn", "2026-01-10"
                    ),
                    400,
                    "Дата начала позже даты конца"
                ),
                Arguments.of(
                    Map.of(),
                    400,
                    "Пустое тело запроса"
                ),
                Arguments.of(
                    Map.of(
                        "employeeId", "abc",
                        "absenceTypeId", "xyz",
                        "startOn", "2026-01-09",
                        "endOn", "2026-01-10"
                    ),
                    400,
                    "Невалидные типы данных"
                )
            );
        }

    }

    public static class DeleteShiftInvalidIdProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(ExtensionContext context) {
            return Stream.of(
                Arguments.of("abc", "Буквы вместо id"),
                Arguments.of("null", "Строка null"),
                Arguments.of("1,abc", "Смешанные значения")
            );
        }

    }

}
