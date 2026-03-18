package plugin.autotests.auth.util;

import org.springframework.stereotype.*;

import plugin.autotests.auth.*;
import plugin.autotests.factory.*;
import plugin.orng.auth.dto.request.*;

@Component
public class AuthContext {

    private final CommonTestDataFactory testData;

    private final AuthClient authClient;

    private String accessToken;

    private String refreshToken;

    public AuthContext(AuthClient authClient, CommonTestDataFactory testData) {

        this.authClient = authClient;
        this.testData = testData;
    }

    public void login(AuthRole role) {
        var credentials = testData.credentials().get(role);
        var response = authClient.login(
            new LoginRequestDto(
                credentials.username(),
                credentials.password())
        );
        this.accessToken = response.getBody().getAccessToken();
        this.refreshToken = response.getBody().getRefreshToken();
    }

    public void refreshToken() {
        var response = authClient.refresh(
            "Bearer " + refreshToken
        );

        this.accessToken = response.getBody().getAccessToken();
        this.refreshToken = response.getBody().getRefreshToken();

    }

    public void logout() {
        if (accessToken != null) {
            try {
                authClient.logout("Bearer " + accessToken);
            } catch (Exception e) {
                System.err.println("Logout failed: " + e.getMessage());
            } finally {
                this.accessToken = null;
                this.refreshToken = null;
            }
        }
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

}
