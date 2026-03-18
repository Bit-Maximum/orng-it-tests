package plugin.autotests.steps;

import io.qameta.allure.Step;
import org.springframework.http.HttpStatus;

import plugin.autotests.auth.*;
import plugin.orng.auth.dto.request.LoginRequestDto;
import plugin.orng.auth.dto.response.AuthenticationResponseDto;

import static org.assertj.core.api.Assertions.assertThat;

import static plugin.autotests.auth.util.JwtValidator.*;

import static plugin.autotests.develop.BaseAuthIT.*;

public class AuthSteps {

    private final AuthClient authClient;

    public AuthSteps(AuthClient authClient) {
        this.authClient = authClient;
    }

    @Step("Аутентификация пользователя: username={username}")
    public AuthenticationResponseDto login(String username, String password) {
        var loginResponse = authClient.login(new LoginRequestDto(username, password));
        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        AuthenticationResponseDto tokens = loginResponse.getBody();
        assertThat(tokens).isNotNull();
        assertTokens(tokens);

        return tokens;
    }

    @Step("Обновление токенов (refresh)")
    public AuthenticationResponseDto refresh(String refreshToken) {
        var refreshResponse = authClient.refresh(bearer(refreshToken));
        assertThat(refreshResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        AuthenticationResponseDto refreshed = refreshResponse.getBody();
        assertThat(refreshed).isNotNull();
        assertTokens(refreshed);

        return refreshed;
    }

    private void assertTokens(AuthenticationResponseDto tokens) {
        assertThat(tokens.getAccessToken()).as("accessToken не должен быть пустым").isNotBlank();
        assertThat(validateJwt(tokens.getAccessToken()))
            .as("accessToken должен быть JWT")
            .isTrue();
        assertThat(tokens.getRefreshToken()).as("refreshToken не должен быть пустым").isNotBlank();
    }

}
