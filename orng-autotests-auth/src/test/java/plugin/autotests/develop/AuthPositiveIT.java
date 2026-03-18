package plugin.autotests.develop;

import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import static plugin.autotests.factory.AuthDataFactory.*;

import static org.assertj.core.api.Assertions.*;

import plugin.autotests.auth.util.*;

@Epic("orng-auth service")
@Story("develop")
@Owner("Maxim Lebedev")
@Severity(SeverityLevel.CRITICAL)
@ExtendWith(AllureJunit5.class)
@TestMethodOrder(MethodOrderer.DisplayName.class)
class AuthPositiveIT extends BaseAuthIT {

    @Test
    @Feature("/login")
    @DisplayName("[positive] Аутентификация: выдаются валидные access/refresh токены")
    void login_shouldIssueValidTokens() {
        var s = steps();
        s.login(
            testData.credentials().get(
                AuthRole.OFFICE_HEAD).username(), testData.credentials().get(
                AuthRole.OFFICE_HEAD).password());
    }

    @Test
    @Feature("/refresh")
    @DisplayName("[positive] Обновление токенов: выдаёт новую пару токенов")
    void refresh_shouldReturnNewTokens() {
        var s = steps();

        var tokens = s.login(
            testData.credentials().get(
                AuthRole.OFFICE_HEAD).username(), testData.credentials().get(
                AuthRole.OFFICE_HEAD).password());

        var refreshed = s.refresh(tokens.getRefreshToken());

        assertThat(refreshed.getAccessToken())
            .as("accessToken должен обновляться при refresh")
            .isNotEqualTo(tokens.getAccessToken());

        assertThat(refreshed.getRefreshToken())
            .as("refreshToken должен обновляться при refresh")
            .isNotEqualTo(tokens.getRefreshToken());
    }

}
