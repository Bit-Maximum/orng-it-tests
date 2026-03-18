package plugin.autotests.feature;

import io.qameta.allure.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import plugin.autotests.auth.dto.AuthenticationResponseDto;
import plugin.autotests.auth.dto.LoginRequestDto;
import plugin.autotests.auth.BaseFeatureIT;
import plugin.autotests.auth.util.*;

import static io.restassured.RestAssured.given;

import static org.assertj.core.api.Assertions.assertThat;

import static org.hamcrest.Matchers.notNullValue;

@Epic("orng-auth service")
@Story("feature")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.CRITICAL)
@Tag("positive")
class AuthFeaturePositiveIT extends BaseFeatureIT {

    @Override
    protected String getBaseUrl() {
        return getConfig().getAuth().getUrl();
    }

    @Test
    @TmsLink("ORNG-T67")
    @Feature("/login")
    @DisplayName("[positive] Успешная выдача токенов при валидных данных")
    void login_success() {
        LoginRequestDto request = new LoginRequestDto(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
            AuthRole.OFFICE_HEAD).password());

        var refreshResponse = given()
            .spec(requestSpec())
            .body(request)
            .when()
            .post("/login")
            .then()
            .statusCode(200)
            .body("accessToken", notNullValue())
            .body("refreshToken", notNullValue())
            .extract().as(AuthenticationResponseDto.class);

        setTokensForCleanup(refreshResponse);

        assertThat(refreshResponse.getAccessToken()).isNotBlank();
        assertThat(refreshResponse.getRefreshToken()).isNotBlank();
    }

    @Test
    @TmsLink("ORNG-T68")
    @Feature("/refresh")
    @DisplayName("[positive] Успешная выдача новой пары токенов")
    void refresh_success() {
        var loginResponse = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        setTokensForCleanup(loginResponse);

        var refreshResponse = given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + loginResponse.getRefreshToken())
            .when()
            .post("/refresh")
            .then()
            .statusCode(200)
            .extract().as(AuthenticationResponseDto.class);

        setTokensForCleanup(refreshResponse);

        assertThat(refreshResponse.getAccessToken())
            .as("Новый accessToken должен отличаться от старого")
            .isNotEqualTo(loginResponse.getAccessToken());

        assertThat(refreshResponse.getRefreshToken())
            .as("Новый refreshToken должен отличаться от старого")
            .isNotEqualTo(loginResponse.getRefreshToken());
    }

    @Test
    @TmsLink("ORNG-T69")
    @Feature("/logout")
    @DisplayName("[positive] Успешный выход (204) и повторный выход (204)")
    void logout_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        setTokensForCleanup(tokens);

        given()
            .spec(authSpec(tokens.getAccessToken()))
            .when()
            .post("/logout")
            .then()
            .statusCode(204);

        given()
            .spec(authSpec(tokens.getAccessToken()))
            .when()
            .post("/logout")
            .then()
            .statusCode(204);

        setTokensForCleanup(null);
    }

    @Test
    @TmsLink("ORNG-T70")
    @Feature("/logout all")
    @DisplayName("[positive] Успешный выход со всех устройств (204) и повторный выход со всех устройств (204)")
    void logoutAll_success() {
        var tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        setTokensForCleanup(tokens);

        given()
            .spec(authSpec(tokens.getAccessToken()))
            .when()
            .post("/logout/all")
            .then()
            .statusCode(204);

        given()
            .spec(authSpec(tokens.getAccessToken()))
            .when()
            .post("/logout")
            .then()
            .statusCode(204);

        setTokensForCleanup(null);
    }

}
