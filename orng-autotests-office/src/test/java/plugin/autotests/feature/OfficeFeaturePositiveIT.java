package plugin.autotests.feature;

import io.qameta.allure.*;
import io.restassured.common.mapper.*;
import io.restassured.http.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import plugin.autotests.auth.BaseFeatureIT;

import plugin.autotests.auth.util.*;
import plugin.orng.office.dto.*;

import java.util.*;

import static plugin.autotests.factory.OfficeDataFactory.*;
import static plugin.autotests.factory.AuthDataFactory.*;

import static io.restassured.RestAssured.given;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@Epic("orng-office service")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.CRITICAL)
@Tag("positive")
public class OfficeFeaturePositiveIT extends BaseFeatureIT {

    @Override
    protected String getBaseUrl() {
        return getConfig().getOffice().getUrl();
    }

    @Test
    @TmsLink("ORNG-T4")
    @Feature("/offices/{officeId}/employees")
    @Story("GET")
    @DisplayName("[positive] Получение списка ID сотрудников, работающих в указанном офисе")
    void getOfficeEmployees_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        List<Long> employeeIds = Allure.step(
            "Запрос списка ID сотрудников офиса [officeId=" + TEST_OFFICE_ID + "]",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("officeId", TEST_OFFICE_ID)
                .log().all()
                .when()
                .get("/offices/{officeId}/employees")
                .then()
                .log().all()
                .statusCode(200)
                .extract().jsonPath().getList(".", Long.class)
        );

        Allure.step(
            "Проверка, что список сотрудников не null", () ->
                assertThat(employeeIds).isNotNull()
        );
    }

    @Test
    @TmsLink("ORNG-T5")
    @Feature("/offices/{officeId}/employees")
    @Story("POST")
    @DisplayName("[positive] Добавление сотрудника в офис")
    void post_OfficeEmployees_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        Long officeId = Allure.step("Получаем ID существующего офиса", () -> {
            return given()
                .spec(authSpec(tokens.getAccessToken()))
                .queryParam("page", 0)
                .queryParam("size", 1)
                .when()
                .get("/offices")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("content[0].id");
        });

        Long employeeId = Allure.step("Получаем ID существующего сотрудника", () -> {
            return given()
                .spec(authSpec(tokens.getAccessToken()))
                .queryParam("page", 0)
                .queryParam("size", 1)
                .when()
                .get("/employees")
                .then()
                .statusCode(200)
                .extract()
                .jsonPath()
                .getLong("content[0].id");
        });

        EmployeeIdsDto body = new EmployeeIdsDto(new HashSet<>(List.of(employeeId)));

        Allure.step(
            "Прикрепление сотрудника [employeeId=" + employeeId + "] в офис [officeId=" + officeId + "]",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("officeId", officeId)
                .body(body)
                .log().all()
                .when()
                .post("/offices/{officeId}/employees")
                .then()
                .log().all()
                .statusCode(200)
        );
    }

    @Test
    @TmsLink("ORNG-T6")
    @Feature("/offices/{officeId}/employees")
    @Story("DELETE")
    @DisplayName("[positive] Удаление сотрудника из офиса")
    void delete_OfficeEmployees_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        long deleteEmployeeId = NEW_EMPLOYEE_ID;
        EmployeeIdsDto body = new EmployeeIdsDto(new HashSet<>(List.of(deleteEmployeeId)));

        Allure.step(
            "Открепление сотрудника [employeeId=" + NEW_EMPLOYEE_ID + "] от офиса [officeId=" +
            TEST_OFFICE_ID + "]",
            () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .delete("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(200))
        ;

        List<Long> idsAfterDelete = Allure.step(
            "Получение списка сотрудников офиса для проверки", () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("officeId", TEST_OFFICE_ID)
                .when()
                .get("/offices/{officeId}/employees")
                .then()
                .statusCode(200)
                .extract().jsonPath().getList(".", Long.class)
        );

        Allure.step(
            "Проверить, что сотрудник [employeeId=" + NEW_EMPLOYEE_ID + "] отсутствует в списке",
            () ->
                assertThat(idsAfterDelete.contains(deleteEmployeeId)).isFalse()
        );
    }

    @Test
    @TmsLink("ORNG-T7")
    @Feature("/offices")
    @Story("GET")
    @DisplayName("[positive] Поиск офисов с пагинацией и фильтрацией")
    void searchOffices_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        OfficePageResponseDto<OfficeDto> response = Allure.step(
            "Поиск офисов: cityId=" + SEARCH_CITY_ID +
            ", page=0, size=20",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .queryParam("cityId", SEARCH_CITY_ID)
                .queryParam("page", 0)
                .queryParam("size", 20)
                .log().all()
                .when()
                .get("/offices")
                .then()
                .log().all()
                .statusCode(200)
                .extract().body().as(new TypeRef<OfficePageResponseDto<OfficeDto>>() {
                })
        );

        Allure.step(
            "Проверка структуры ответа (content и page не null)", () -> {
                assertThat(response.getContent()).isNotNull();
                assertThat(response.getPage()).isNotNull();
            });

        Allure.step(
            "Проверка данных первого офиса: cityId=" + SEARCH_CITY_ID + ", name содержит '" +
            SEARCH_NAME_PART + "'", () -> {
                OfficeDto firstOffice = (OfficeDto) response.getContent().getFirst();
                assertThat(firstOffice.getCityId()).isEqualTo(SEARCH_CITY_ID);
                assertThat(firstOffice.getName()).contains(SEARCH_NAME_PART);
            });
    }

    @Test
    @TmsLink("ORNG-T8")
    @Feature("/offices/{officeId}/extended")
    @Story("GET")
    @DisplayName("[positive] Получение расширенной информации об офисе")
    void getOfficeExtended_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        var extendedOffice = Allure.step(
            "Запрос расширенной информации об офисе [officeId=" + TEST_OFFICE_ID + "]",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("officeId", TEST_OFFICE_ID)
                .log().all()
                .when()
                .get("/offices/{officeId}/extended")
                .then()
                .log().all()
                .statusCode(200)
                .extract().as(OfficeExtendedDto.class)
        );

        Allure.step(
            "Проверка, что получен офис [id=" + TEST_OFFICE_ID + "] с объектом WorkingHours",
            () -> {
                assertThat(extendedOffice.getId()).isEqualTo(TEST_OFFICE_ID);
                assertThat(extendedOffice.getWorkingHours()).isNotNull();
            });

        Allure.step(
            "Проверка вложенного объекта WorkingHours (dayOfWeek 1-7, startsOn не null)",
            () -> {
                WorkingHoursDto hours = extendedOffice.getWorkingHours().getFirst();
                assertThat(hours.getDayOfWeek()).isBetween(1, 7);
                assertThat(hours.getStartsOn()).isNotNull();
            });
    }

    @Test
    @TmsLink("ORNG-T9")
    @Feature("/offices/by-head/{employeeId}")
    @Story("GET")
    @DisplayName("[positive] Получение офиса по ID руководителя")
    void getOfficeByHead_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        var office = Allure.step(
            "Запрос офиса по ID руководителя [employeeId=" + OFFICE_HEAD_ID + "]",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("employeeId", OFFICE_HEAD_ID)
                .log().all()
                .when()
                .get("/offices/by-head/{employeeId}")
                .then()
                .log().all()
                .statusCode(200)
                .extract().as(OfficeExtendedDto.class)
        );

        Allure.step(
            "Проверка, что получен офис [id=" + TEST_OFFICE_ID + "] с руководителем [headId=" +
            OFFICE_HEAD_ID + "]",
            () -> {
                assertThat(office.getId()).isEqualTo(TEST_OFFICE_ID);
                assertThat(office.getHeadId()).isEqualTo(OFFICE_HEAD_ID);
            });
    }

    @Test
    @TmsLink("ORNG-T10")
    @Feature("/offices/by-employee/{employeeId}")
    @Story("GET")
    @DisplayName("[positive] Получение списка офисов по ID сотрудника")
    void getOfficesByEmployee_success() {
        var tokens = login(
            getTestData().credentials().get(AuthRole.USER).username(),
            getTestData().credentials().get(AuthRole.USER).password());

        List<OfficeDto> offices = Allure.step(
            "Запрос списка офисов сотрудника [employeeId=" + TEST_EMPLOYEE_ID + "]",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("employeeId", TEST_EMPLOYEE_ID)
                .log().all()
                .when()
                .get("/offices/by-employee/{employeeId}")
                .then()
                .log().all()
                .statusCode(200)
                .extract().jsonPath().getList(".", OfficeDto.class)
        );

        Allure.step(
            "Проверка, что список офисов не null", () -> {
                assertThat(offices).isNotNull();
            });

        Allure.step(
            "Проверить структуру первого офиса (id не null, code не пустой)", () -> {
                if (!offices.isEmpty()) {
                    assertThat(offices.getFirst().getId()).isNotNull();
                    assertThat(offices.getFirst().getCode()).isNotBlank();
                }
            });
    }

    @Test
    @TmsLink("ORNG-T11")
    @Feature("/working-hours/by-office/{officeId}")
    @Story("GET")
    @DisplayName("[positive] Получение часов работы по ID офиса")
    void getWorkingHoursByOffice_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        List<WorkingHoursDto> workingHours = Allure.step(
            "Запрос списка рабочих часов офисов [officeId=" + TEST_OFFICE_ID + "]",
            () -> given()
                .spec(authSpec(tokens.getAccessToken()))
                .pathParam("officeId", TEST_OFFICE_ID)
                .log().all()
                .when()
                .get("/working-hours/by-office/{officeId}")
                .then()
                .log().all()
                .statusCode(200)
                .extract().jsonPath().getList(".", WorkingHoursDto.class)
        );

        Allure.step(
            "Проверить, что список рабочих часов не null", () -> {
                assertThat(workingHours).isNotNull();
            });
    }

}
