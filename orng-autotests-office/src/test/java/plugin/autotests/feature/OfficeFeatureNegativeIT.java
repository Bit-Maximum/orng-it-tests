package plugin.autotests.feature;

import io.qameta.allure.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import plugin.autotests.auth.BaseFeatureIT;
import plugin.autotests.auth.util.*;
import plugin.autotests.dto.*;

import java.util.List;

import static plugin.autotests.factory.AuthDataFactory.*;
import static plugin.autotests.factory.OfficeDataFactory.*;

import static io.restassured.RestAssured.given;

@Epic("orng-office service")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.CRITICAL)
@Tag("negative")
public class OfficeFeatureNegativeIT extends BaseFeatureIT {

    @Override
    protected String getBaseUrl() {
        return getConfig().getOffice().getUrl();
    }

    @Test
    @TmsLink("ORNG-T12")
    @Feature("/offices/{officeId}/employees")
    @Story("GET")
    @DisplayName("[negative] Получение сотрудников офиса без токена — 401")
    void getOfficeEmployees_noToken_shouldReturn401() {
        Allure.step(
            "GET /offices/" + TEST_OFFICE_ID + "/employees без авторизации", () ->
                given()
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T18")
    @Feature("/offices/{officeId}/employees")
    @Story("POST")
    @DisplayName("[negative] Добавление сотрудника без токена — 401")
    void postOfficeEmployees_noToken_shouldReturn401() {
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "POST /offices/" + TEST_OFFICE_ID + "/employees без авторизации", () ->
                given()
                    .contentType("application/json")
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .post("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T19")
    @Feature("/offices/{officeId}/employees")
    @Story("DELETE")
    @DisplayName("[negative] Удаление сотрудника без токена — 401")
    void deleteOfficeEmployees_noToken_shouldReturn401() {
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "DELETE /offices/" + TEST_OFFICE_ID + "/employees без авторизации", () ->
                given()
                    .contentType("application/json")
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .delete("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T20")
    @Feature("/offices")
    @Story("GET")
    @DisplayName("[negative] Поиск офисов без токена — 401")
    void searchOffices_noToken_shouldReturn401() {
        Allure.step(
            "GET /offices без авторизации", () ->
                given()
                    .queryParam("page", 0)
                    .queryParam("size", 20)
                    .log().all()
                    .when()
                    .get("/offices")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T21")
    @Feature("/offices/{officeId}/extended")
    @Story("GET")
    @DisplayName("[negative] Получение расширенной информации об офисе без токена — 401")
    void getOfficeExtended_noToken_shouldReturn401() {
        Allure.step(
            "GET /offices/" + TEST_OFFICE_ID + "/extended без авторизации", () ->
                given()
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/offices/{officeId}/extended")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T22")
    @Feature("/offices/by-head/{employeeId}")
    @Story("GET")
    @DisplayName("[negative] Получение офисов по руководителю без токена — 401")
    void getOfficeByHead_noToken_shouldReturn401() {
        Allure.step(
            "GET /offices/by-head/" + OFFICE_HEAD_ID + " без авторизации", () ->
                given()
                    .pathParam("employeeId", OFFICE_HEAD_ID)
                    .log().all()
                    .when()
                    .get("/offices/by-head/{employeeId}")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T23")
    @Feature("/offices/by-employee/{employeeId}")
    @Story("GET")
    @DisplayName("[negative] Получение офисов по сотруднику без токена — 401")
    void getOfficesByEmployee_noToken_shouldReturn401() {
        Allure.step(
            "GET /offices/by-employee/" + TEST_EMPLOYEE_ID + " без авторизации", () ->
                given()
                    .pathParam("employeeId", TEST_EMPLOYEE_ID)
                    .log().all()
                    .when()
                    .get("/offices/by-employee/{employeeId}")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T24")
    @Feature("/working-hours/by-office/{officeId}")
    @Story("GET")
    @DisplayName("[negative] Получение рабочих часов офиса без токена — 401")
    void getWorkingHours_noToken_shouldReturn401() {
        Allure.step(
            "GET /working-hours/by-office/" + TEST_OFFICE_ID + " без авторизации", () ->
                given()
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/working-hours/by-office/{officeId}")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T25")
    @Feature("/offices/{officeId}/employees")
    @Story("GET")
    @DisplayName("[negative] Получение сотрудников офиса с невалидным токеном — 401")
    void getOfficeEmployees_invalidToken_shouldReturn401() {
        Allure.step(
            "GET с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T26")
    @Feature("/offices/{officeId}/employees")
    @Story("POST")
    @DisplayName("[negative] Добавление сотрудника с невалидным токеном — 401")
    void postOfficeEmployees_invalidToken_shouldReturn401() {
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "POST с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .post("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T27")
    @Feature("/offices/{officeId}/employees")
    @Story("DELETE")
    @DisplayName("[negative] Удаление сотрудника с невалидным токеном — 401")
    void deleteOfficeEmployees_invalidToken_shouldReturn401() {
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "DELETE с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .delete("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T28")
    @Feature("/offices")
    @Story("GET")
    @DisplayName("[negative] Поиск офисов с невалидным токеном — 401")
    void searchOffices_invalidToken_shouldReturn401() {
        Allure.step(
            "GET /offices с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .queryParam("page", 0)
                    .queryParam("size", 20)
                    .log().all()
                    .when()
                    .get("/offices")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T29")
    @Feature("/offices/{officeId}/extended")
    @Story("GET")
    @DisplayName("[negative] Получение расширенной информации об офисе с невалидным токеном — 401")
    void getOfficeExtended_invalidToken_shouldReturn401() {
        Allure.step(
            "GET /offices/" + TEST_OFFICE_ID + "/extended с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/offices/{officeId}/extended")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T30")
    @Feature("/offices/by-head/{employeeId}")
    @Story("GET")
    @DisplayName("[negative] Получение офисов по руководителю с невалидным токеном — 401")
    void getOfficeByHead_invalidToken_shouldReturn401() {
        Allure.step(
            "GET /offices/by-head/" + OFFICE_HEAD_ID + " с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("employeeId", OFFICE_HEAD_ID)
                    .log().all()
                    .when()
                    .get("/offices/by-head/{employeeId}")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T31")
    @Feature("/offices/by-employee/{employeeId}")
    @Story("GET")
    @DisplayName("[negative] Получение офисов по сотруднику с невалидным токеном — 401")
    void getOfficesByEmployee_invalidToken_shouldReturn401() {
        Allure.step(
            "GET /offices/by-employee/" + TEST_EMPLOYEE_ID + " с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("employeeId", TEST_EMPLOYEE_ID)
                    .log().all()
                    .when()
                    .get("/offices/by-employee/{employeeId}")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T32")
    @Feature("/working-hours/by-office/{officeId}")
    @Story("GET")
    @DisplayName("[negative] Получение рабочие часы офиса с невалидным токеном — 401")
    void getWorkingHours_invalidToken_shouldReturn401() {
        Allure.step(
            "GET /working-hours/by-office/" + TEST_OFFICE_ID + " с невалидным токеном", () ->
                given()
                    .spec(authSpec(INVALID_TOKEN))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/working-hours/by-office/{officeId}")
                    .then()
                    .log().all()
                    .statusCode(401)
        );
    }

    @Test
    @TmsLink("ORNG-T33")
    @Feature("/offices/{officeId}/employees")
    @Story("POST")
    @DisplayName("[negative] Добавление сотрудника под ролью без прав на запись — 403")
    void postOfficeEmployees_forbidden_shouldReturn403() {
        var tokens = login(
            getTestData().credentials().get(AuthRole.USER).username(),
            getTestData().credentials().get(AuthRole.USER).password());
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "POST /offices/" + TEST_OFFICE_ID +
            "/employees от пользователя без прав на запись", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .post("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(403)
        );
    }

    @Test
    @TmsLink("ORNG-T34")
    @Feature("/offices/{officeId}/employees")
    @Story("DELETE")
    @DisplayName("[negative] Удаление сотрудника под ролью без прав на запись — 403")
    void deleteOfficeEmployees_forbidden_shouldReturn403() {
        var tokens = login(
            getTestData().credentials().get(AuthRole.USER).username(),
            getTestData().credentials().get(AuthRole.USER).password());
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "DELETE /offices/" + TEST_OFFICE_ID +
            "/employees от пользователя без прав на запись", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .delete("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(403)
        );
    }

    @Test
    @TmsLink("ORNG-T35")
    @Feature("/offices/{officeId}/employees")
    @Story("GET")
    @DisplayName("[negative] Получение сотрудников несуществующего офиса — 404")
    void getOfficeEmployees_nonExistentOffice_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        Allure.step(
            "GET /offices/" + NON_EXISTENT_OFFICE_ID + "/employees — офис не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", NON_EXISTENT_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

    @Test
    @TmsLink("ORNG-T36")
    @Feature("/offices/{officeId}/employees")
    @Story("POST")
    @DisplayName("[negative] Добавление сотрудника в несуществующий офис — 404")
    void postOfficeEmployees_nonExistentOffice_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "POST /offices/" + NON_EXISTENT_OFFICE_ID + "/employees — офис не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", NON_EXISTENT_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .post("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

    @Test
    @TmsLink("ORNG-T37")
    @Feature("/offices/{officeId}/employees")
    @Story("DELETE")
    @DisplayName("[negative] Удаление сотрудника из несуществующего офиса — 404")
    void deleteOfficeEmployees_nonExistentOffice_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NEW_EMPLOYEE_ID));

        Allure.step(
            "DELETE /offices/" + NON_EXISTENT_OFFICE_ID + "/employees — офис не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", NON_EXISTENT_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .delete("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

    @Test
    @TmsLink("ORNG-T38")
    @Feature("/offices/{officeId}/extended")
    @Story("GET")
    @DisplayName("[negative] Получение расширенной информации о несуществующем офисе — 404")
    void getOfficeExtended_nonExistentOffice_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        Allure.step(
            "GET /offices/" + NON_EXISTENT_OFFICE_ID + "/extended — офис не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", NON_EXISTENT_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/offices/{officeId}/extended")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

    @Test
    @TmsLink("ORNG-T39")
    @Feature("/offices/by-head/{employeeId}")
    @Story("GET")
    @DisplayName("[negative] Получение офисов по несуществующему руководителю — 404")
    void getOfficeByHead_nonExistentHead_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        Allure.step(
            "GET /offices/by-head/" + NON_EXISTENT_EMPLOYEE_ID +
            " — руководитель не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("employeeId", NON_EXISTENT_EMPLOYEE_ID)
                    .log().all()
                    .when()
                    .get("/offices/by-head/{employeeId}")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

    @Test
    @TmsLink("ORNG-T41")
    @Feature("/working-hours/by-office/{officeId}")
    @Story("GET")
    @DisplayName("[negative] Получение рабочих часов несуществующего офиса — 404")
    void getWorkingHours_nonExistentOffice_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        Allure.step(
            "GET /working-hours/by-office/" + NON_EXISTENT_OFFICE_ID +
            " — офис не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", NON_EXISTENT_OFFICE_ID)
                    .log().all()
                    .when()
                    .get("/working-hours/by-office/{officeId}")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

    @Test
    @TmsLink("ORNG-T42")
    @Feature("/offices/{officeId}/employees")
    @Story("POST")
    @DisplayName("[negative] Добавление несуществующего сотрудника в офис — 404")
    void postOfficeEmployees_nonExistentEmployee_shouldReturn404() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        EmployeeIdsDto body = new EmployeeIdsDto(List.of(NON_EXISTENT_EMPLOYEE_ID));

        Allure.step(
            "POST /offices/" + TEST_OFFICE_ID + "/employees с employeeId=" +
            NON_EXISTENT_EMPLOYEE_ID + " — сотрудник не найден", () ->
                given()
                    .spec(authSpec(tokens.getAccessToken()))
                    .pathParam("officeId", TEST_OFFICE_ID)
                    .body(body)
                    .log().all()
                    .when()
                    .post("/offices/{officeId}/employees")
                    .then()
                    .log().all()
                    .statusCode(404)
        );
    }

}
