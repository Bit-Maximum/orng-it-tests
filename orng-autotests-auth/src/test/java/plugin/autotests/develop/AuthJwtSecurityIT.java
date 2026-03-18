package plugin.autotests.develop;

import io.jsonwebtoken.Claims;
import io.qameta.allure.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import plugin.autotests.auth.dto.AuthenticationResponseDto;
import plugin.autotests.auth.BaseFeatureIT;

import plugin.autotests.auth.util.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;

import static io.restassured.RestAssured.given;

import static org.assertj.core.api.Assertions.assertThat;

import static org.hamcrest.Matchers.is;

import static plugin.autotests.factory.AuthDataFactory.*;

@Epic("orng-auth service")
@Feature("JWT Security & Claims")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.BLOCKER)
@Tag("security")
public class AuthJwtSecurityIT extends BaseFeatureIT {

    @Override
    protected String getBaseUrl() {
        return getConfig().getAuth().getUrl();
    }

    @Test
    @Story("Структура токена (Claims)")
    @DisplayName("Access Token: проверка структуры и обязательных полей (iss, sub, iat, exp)")
    void accessToken_checkStructure() {
        AuthenticationResponseDto response = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());
        String accessToken = response.getAccessToken();

        Claims claims = JwtTestHelper.getClaimsFromTokenUnsafe(accessToken);

        assertThat(claims.getSubject())
            .as("Subject (sub) должен совпадать с логином пользователя")
            .isEqualTo(getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username());

        assertThat(claims.getIssuer())
            .as("Issuer (iss) должен быть заполнен")
            .isNotBlank();

        assertThat(claims.get("token_type"))
            .as("Тип токена (token_type) должен быть ACCESS")
            .isEqualTo("ACCESS");

        assertThat(claims.get("user_id"))
            .as("Поле user_id должно присутствовать")
            .isNotNull();

        assertThat(claims.get("authorities"))
            .as("Список ролей (authorities) должен присутствовать")
            .isNotNull();

        Date now = new Date();
        assertThat(claims.getIssuedAt())
            .as("Дата выдача (iat) должна быть в прошлом")
            .isBefore(now);

        assertThat(claims.getExpiration())
            .as("Дата истечения (exp) должна быть в будущем")
            .isAfter(now);
    }

    @Test
    @Story("Проверка подписи (Signature)")
    @DisplayName("Модификация Payload (подмена данных) без обновления подписи -> 401")
    void signature_tamperedPayload_shouldReturn401() {
        String validToken = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()).getAccessToken();

        String[] parts = validToken.split("\\.");
        String payloadJson = new String(
            Base64.getUrlDecoder().decode(parts[1]),
            StandardCharsets.UTF_8);

        String tamperedPayloadJson = payloadJson.replace(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), "fake_user");

        String tamperedPayloadBase64 = Base64.getUrlEncoder().withoutPadding()
            .encodeToString(tamperedPayloadJson.getBytes(StandardCharsets.UTF_8));

        String forgedToken = parts[0] + "." + tamperedPayloadBase64 + "." + parts[2];

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + forgedToken)
            .when()
            .post("/logout")
            .then()
            .statusCode(401)
            .body("title", is("Invalid token"));
    }

    @Test
    @Story("Проверка подписи (Signature)")
    @DisplayName("Токен, подписанный чужим RSA ключом -> 401")
    void signature_wrongKey_shouldReturn401() {
        String validToken = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()).getAccessToken();
        Claims claims = JwtTestHelper.getClaimsFromTokenUnsafe(validToken);

        String forgedToken = JwtTestHelper.createTokenSignedWithWrongKey(claims);

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + forgedToken)
            .when()
            .post("/logout")
            .then()
            .statusCode(401);
    }

    @Test
    @Story("Алгоритм (Algorithm)")
    @DisplayName("('alg': 'none') -> 401")
    void algorithm_none_shouldReturn401() {
        String validToken = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password()).getAccessToken();
        Claims claims = JwtTestHelper.getClaimsFromTokenUnsafe(validToken);

        String noneToken = JwtTestHelper.createTokenWithNoneAlg(claims);

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + noneToken)
            .when()
            .post("/logout")
            .then()
            .statusCode(401);
    }

    @Test
    @Story("Тип токена (Claims)")
    @DisplayName("Использование Access Token вместо Refresh Token на эндпоинте /refresh -> 401")
    void tokenType_useAccessOnRefresh_shouldFail() {
        AuthenticationResponseDto tokens = login(
            getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).username(), getTestData().credentials().get(
                AuthRole.OFFICE_HEAD).password());

        given()
            .spec(requestSpec())
            .header("Authorization", "Bearer " + tokens.getAccessToken())
            .when()
            .post("/refresh")
            .then()
            .statusCode(401)
            .body("title", is("Invalid token"));
    }

}
