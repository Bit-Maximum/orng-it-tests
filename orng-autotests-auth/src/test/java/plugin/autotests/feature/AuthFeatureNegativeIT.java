package plugin.autotests.feature;

import io.qameta.allure.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import plugin.autotests.auth.dto.AuthenticationResponseDto;
import plugin.autotests.auth.dto.LoginRequestDto;
import plugin.autotests.auth.BaseFeatureIT;
import plugin.autotests.auth.util.*;

import static plugin.autotests.factory.AuthDataFactory.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("orng-auth service")
@Story("feature")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.CRITICAL)
@Tag("negative")
class AuthFeatureNegativeIT extends BaseFeatureIT {

    @Override
    protected String getBaseUrl() {
        return getConfig().getAuth().getUrl();
    }

    @Test
    @TmsLink("ORNG-T71")
    @Feature("/refresh")
    @DisplayName("[negative] Использование GET вместо POST -> 405")
    void refresh_wrongHttpMethod_shouldReturn405() {
        given()
            .spec(requestSpec())
            .when()
            .get("/refresh")
            .then()
            .statusCode(405);
    }

    @Test
    @TmsLink("ORNG-T72")
    @Feature("/logout")
    @DisplayName("[negative] Использование GET вместо POST -> 405")
    void logout_wrongHttpMethod_shouldReturn405() {
        given()
            .spec(requestSpec())
            .when()
            .get("/logout")
            .then()
            .statusCode(405);
    }

    @Test
    @TmsLink("ORNG-T73")
    @Feature("/logoutAll")
    @DisplayName("[negative] Использование GET вместо POST -> 405")
    void logoutAll_wrongHttpMethod_shouldReturn405() {
        given()
            .spec(requestSpec())
            .when()
            .get("/logout/all")
            .then()
            .statusCode(405);
    }

    @Test
    @TmsLink("ORNG-T74")
    @Feature("/login")
    @DisplayName("[negative] Использование GET вместо POST -> 405")
    void login_wrongHttpMethod_shouldReturn405() {
        given()
            .spec(requestSpec())
            .when()
            .get("/login")
            .then()
            .statusCode(405);
    }

    @Test
    @TmsLink("ORNG-T75")
    @Feature("/login")
    @DisplayName("[negative] Неверный логин или пароль -> 404")
    void login_invalidCredentials_shouldReturn404() {
        LoginRequestDto request = new LoginRequestDto(
            "non_existent_user_" + System.currentTimeMillis(),
            "some_random_pass"
        );

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(404)
            .body("title", is("Invalid credentials"))
            .body("detail", is("Неверный логин или пароль."))
            .body("instance", is("/auth/login"));
    }

    @Test
    @TmsLink("ORNG-T76")
    @Feature("/login")
    @DisplayName("[negative] Пустое имя пользователя и пароль -> 400")
    void login_validationError_emptyUsernameAndPassword_shouldReturn400() {
        String jsonBody = String.format("{\"username\": \"%s\"}", "");

        given()
            .spec(requestSpec())
            .body(jsonBody)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", is("Validation error"))
            .body("errors.password", containsString("Пароль не может быть пустым"))
            .body("errors.username", containsString("Имя пользователя не может быть пустым"));

    }

    @Test
    @TmsLink("ORNG-T77")
    @Feature("/login")
    @DisplayName("[negative] Отсутствует обязательное поле password -> 400")
    void login_missingField_shouldReturn400() {
        String jsonBody = String.format(
            "{\"username\": \"%s\"}", getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username());

        given()
            .spec(requestSpec())
            .body(jsonBody)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", is("Validation error"))
            .body("errors.password", is("Пароль не может быть пустым"));
    }

    @Test
    @TmsLink("ORNG-T78")
    @Feature("/login")
    @DisplayName("[negative] Короткий пароль -> 400 Validation Error")
    void login_validationError_passwordTooShort_shouldReturn400() {
        LoginRequestDto request = new LoginRequestDto("ValidUser", "123");

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", is("Validation error"))
            .body("detail", is("Ошибка в одном или нескольких полях."))
            .body("errors.password", is("Пароль должен содержать от 8 до 255 символов"));
    }

    @Test
    @TmsLink("ORNG-T79")
    @Feature("/login")
    @DisplayName("[negative] Слишком длинный пароль (>255) -> 400")
    void login_validationError_passwordTooLong_shouldReturn400() {
        String longPassword = "a".repeat(256);
        LoginRequestDto request = new LoginRequestDto(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), longPassword);

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", is("Validation error"))
            .body(
                "errors.password",
                containsString("Пароль должен содержать от 8 до 255 символов"));
    }

    @Test
    @TmsLink("ORNG-T80")
    @Feature("/login")
    @DisplayName("[negative] Пустое имя пользователя -> 400")
    void login_validationError_emptyUsername_shouldReturn400() {
        LoginRequestDto request = new LoginRequestDto("", "ValidPass123_");

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", is("Validation error"))
            .body("errors.username", containsString("Имя пользователя не может быть пустым"));
    }

    @Test
    @TmsLink("ORNG-T81")
    @Feature("/login")
    @DisplayName("[negative] Слишком длинное имя пользователя (>128) -> 400")
    void login_validationError_usernameTooLong_shouldReturn400() {
        String longUsername = "a".repeat(129);
        LoginRequestDto request = new LoginRequestDto(
            longUsername, getTestData().credentials().get(
            AuthRole.OFFICE_HEAD).password());

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", is("Validation error"))
            .body(
                "errors.username",
                containsString("Имя пользователя должно содержать от 5 до 128 символов"));
    }

    @Test
    @TmsLink("ORNG-T82")
    @Feature("/login")
    @DisplayName("[negative] Вход с несуществующим логином, но ВАЛИДНЫМ паролем другого юзера -> 404")
    void login_randomUsername_validPassword_shouldReturn404() {
        String randomUsername = "someuser_" + System.currentTimeMillis();

        LoginRequestDto request = new LoginRequestDto(
            randomUsername, getTestData().credentials().get(
            AuthRole.OFFICE_HEAD).password());

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(404)
            .body("title", is("Invalid credentials"));
    }

    @Test
    @TmsLink("ORNG-T83")
    @Feature("/login")
    @DisplayName("[negative] SQL Injection в логине -> 404")
    void login_sqlInjection_shouldFail_shouldReturn404() {
        String injection = "' OR '1'='1";
        String randomPass = "anything";

        LoginRequestDto request = new LoginRequestDto(injection, randomPass);

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(404);
    }

    @Test
    @TmsLink("ORNG-T84")
    @Feature("/login")
    @DisplayName("[negative] Проверка чувствительности регистра логина")
    void login_caseSensitivity_check_shouldReturn404() {
        LoginRequestDto wrongCaseLogin = new LoginRequestDto(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username().toUpperCase(),
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        given()
            .spec(requestSpec())
            .body(wrongCaseLogin)
            .when()
            .post("/login")
            .then()
            .log().ifValidationFails()
            .statusCode(404);
    }

    @Test
    @TmsLink("ORNG-T85")
    @Feature("/login")
    @DisplayName("[negative] Пробелы в начале/конце логина -> не должны обрезаться (404)")
    void login_withSpaces_shouldReturn404() {
        LoginRequestDto request = new LoginRequestDto(
            " " + getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username() + " ", getTestData().credentials().get(
            AuthRole.OFFICE_HEAD).password());

        given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(404);
    }

    @Test
    @TmsLink("ORNG-T86")
    @Feature("/login")
    @DisplayName("[negative] Некорректный синтаксис JSON -> 400")
    void login_malformedJson_shouldReturn400() {
        String brokenJson = "{\"username\": \"user\", \"password\": \"pass\"";

        given()
            .spec(requestSpec())
            .body(brokenJson)
            .when()
            .post("/login")
            .then()
            .statusCode(400)
            .body("title", containsString("Bad Request"))
            .body("status", is(400));
    }

    @Test
    @TmsLink("ORNG-T87")
    @Feature("/login")
    @DisplayName("[negative] Неверный Content-Type -> 415")
    void login_wrongContentType_shouldReturn415() {
        LoginRequestDto request = new LoginRequestDto(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
            AuthRole.OFFICE_HEAD).password());

        given()
            .spec(requestSpec())
            .contentType("text/plain")
            .body(request.toString())
            .when()
            .post("/login")
            .then()
            .statusCode(415);
    }

    @Test
    @TmsLink("ORNG-T88")
    @Feature("/refresh")
    @DisplayName("[negative] Невалидный токен (формат) -> 401")
    void refresh_invalidToken_shouldReturn401() {
        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer not-a-jwt-token")
            .when()
            .post("/refresh")
            .then()
            .statusCode(401)
            .body("title", is("Invalid token"))
            .body("detail", is("Токен просрочен или неверного формата."));
    }

    @Test
    @TmsLink("ORNG-T89")
    @Feature("/refresh")
    @DisplayName("[negative] Отсутствует заголовок -> 401")
    void refresh_missingHeader_shouldReturn400() {

        given()
            .spec(requestSpec())
            .when()
            .post("/refresh")
            .then()
            .statusCode(401);
    }

    @Test
    @TmsLink("ORNG-T90")
    @Feature("/refresh")
    @DisplayName("[negative] Повторное использование старого refreshToken -> 401")
    void refresh_reuseOldToken_shouldReturn401() {
        var tokens = given()
            .spec(requestSpec())
            .body(new LoginRequestDto(
                getTestData().credentials().get(
                    AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()))
            .post("/login")
            .then().statusCode(200)
            .extract().as(AuthenticationResponseDto.class);

        setTokensForCleanup(tokens);

        var refreshResponse = given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + tokens.getRefreshToken())
            .post("/refresh")
            .then().statusCode(200)
            .extract().as(AuthenticationResponseDto.class);

        setTokensForCleanup(refreshResponse);

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + tokens.getRefreshToken())
            .when()
            .post("/refresh")
            .then()
            .statusCode(401)
            .body("title", is("Invalid token"));
    }

    @Test
    @TmsLink("ORNG-T91")
    @Feature("/refresh")
    @DisplayName("[negative] Попытка использовать Access Token вместо Refresh Token -> 401")
    void refresh_withAccessToken_shouldReturn401() {
        var tokens = given()
            .spec(requestSpec())
            .body(new LoginRequestDto(
                getTestData().credentials().get(
                    AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()))
            .post("/login")
            .then().statusCode(200)
            .extract().as(AuthenticationResponseDto.class);
        setTokensForCleanup(tokens);

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + tokens.getAccessToken())
            .when()
            .post("/refresh")
            .then()
            .statusCode(401)
            .body("title", is("Invalid token"));
    }

    @Test
    @TmsLink("ORNG-T92")
    @Feature("/refresh")
    @DisplayName("[negative] Попытка обновления после logout -> 401")
    void refresh_afterLogout_shouldReturn401() {
        var tokens = given()
            .spec(requestSpec())
            .body(new LoginRequestDto(
                getTestData().credentials().get(
                    AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()))
            .post("/login")
            .then().statusCode(200)
            .extract().as(AuthenticationResponseDto.class);

        given()
            .spec(authSpec(tokens.getAccessToken()))
            .post("/logout")
            .then().statusCode(204);

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + tokens.getRefreshToken())
            .when()
            .post("/refresh")
            .then()
            .statusCode(401)
            .body("title", is("Invalid token"));
    }

    @Test
    @TmsLink("ORNG-T93")
    @Feature("/logout")
    @DisplayName("[negative] Без токена -> 401")
    void logout_missingToken_shouldReturn401() {
        given()
            .spec(requestSpec())
            .when()
            .post("/logout")
            .then()
            .statusCode(401);
    }

    @Test
    @TmsLink("ORNG-T95")
    @Feature("/logout")
    @DisplayName("[negative] Неверная схема авторизации (не Bearer) -> 401")
    void logout_wrongAuthScheme_shouldReturn401() {
        var tokens = given()
            .spec(requestSpec())
            .body(new LoginRequestDto(
                getTestData().credentials().get(
                    AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()))
            .post("/login")
            .then().statusCode(200)
            .extract().as(AuthenticationResponseDto.class);

        setTokensForCleanup(tokens);

        given()
            .spec(requestSpec())
            .header("Authorization", "Basic " + tokens.getAccessToken())
            .when()
            .post("/logout")
            .then()
            .statusCode(401)
            .body("detail", containsString("Пользователь не аутентифицирован."));
    }

}
