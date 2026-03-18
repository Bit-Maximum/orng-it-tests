package plugin.autotests.develop;

import com.fasterxml.jackson.databind.JsonNode;
import feign.FeignException;
import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import plugin.autotests.factory.AuthDataFactory;
import plugin.orng.auth.dto.request.LoginRequestDto;

import static io.qameta.allure.Allure.step;

@Epic("orng-auth service")
@Story("develop")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.CRITICAL)
@ExtendWith(AllureJunit5.class)
@Tag("negative")
class AuthNegativeIT extends BaseAuthIT {

    @Test
    @Feature("/login")
    @DisplayName("[negative] Неверный логин или пароль -> 404")
    void login_invalidCredentials_shouldReturn404() {
        String username = AuthDataFactory.uniqueUsername();
        String password = AuthDataFactory.password(16);

        FeignException e = step(
            "Аутентификация с неверным логином или паролем должна вернуть 404", () ->
                expectFeignStatus(
                    404,
                    () -> authClient.login(new LoginRequestDto(username, password)))
        );

        step(
            "Проверка контракта ошибки", () ->
                requireProblem(
                    e,
                    "/auth/login",
                    "Invalid credentials",
                    "Неверный логин или пароль."
                )
        );
    }

    @Test
    @Feature("/login")
    @DisplayName("[negative] Слишком короткий пароль -> 400")
    void login_validationError_passwordTooShort_shouldReturn400() {
        String username = "validUser";
        String password = "123";

        FeignException e = step(
            "Аутентификация с коротким паролем должна вернуть 400", () ->
                expectFeignStatus(
                    400,
                    () -> authClient.login(new LoginRequestDto(username, password)))
        );

        JsonNode pd = step(
            "Проверка контракта ошибки", () ->
                requireProblem(
                    e,
                    "/auth/login",
                    "Validation error",
                    "Ошибка в одном или нескольких полях."
                )
        );

        step(
            "Проверить errors.password", () ->
                assertValidationErrorField(
                    pd, "password",
                    "Пароль должен содержать от 8 до 255 символов")
        );
    }

    @Test
    @Feature("/login")
    @DisplayName("[negative] Невалидный токен -> 401")
    void refresh_invalidToken_shouldReturn401() {
        FeignException e = step(
            "Refresh с невалидным токеном должен вернуть 401", () ->
                expectFeignStatus(401, () -> authClient.refresh(bearer("not-a-jwt")))
        );

        step(
            "Проверка контракта ошибки", () ->
                requireProblem(
                    e,
                    "/auth/refresh",
                    "Invalid token",
                    "Токен просрочен или неверного формата."
                )
        );
    }

}
