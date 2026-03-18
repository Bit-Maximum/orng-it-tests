import io.qameta.allure.*;
import org.springframework.beans.factory.annotation.*;

import org.junit.jupiter.api.*;

import plugin.autotests.auth.util.*;
import plugin.autotests.factory.*;
import plugin.autotests.ui.BaseUiTest;
import plugin.autotests.ui.auth.*;

import static org.junit.jupiter.api.Assertions.*;

@Epic("UI orng-auth service")
@Feature("Авторизация")
@Owner("Maxim Lebedev")
@Tag("ui")
@Tag("auth")
class LoginUITest extends BaseUiTest {

    private LoginPage loginPage;

    @BeforeEach
    void init() {
        loginPage = new LoginPage(getDriver());
        loginPage.open();
    }

    @Test
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("Успешный логин и выход")
    void loginSuccess() {
        loginPage.login(
            getTestData().credentials().get(AuthRole.OFFICE_HEAD).username(),
            getTestData().credentials().get(AuthRole.OFFICE_HEAD).password());

        assertTrue(loginPage.isLoggedIn(), "Кнопка 'Выход' должна быть видна");

        loginPage.logout();
    }

    @Test
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("Ошибка при неверных данных")
    void loginInvalidCredentials() {
        loginPage.login("wrong_user", "wrong_pass_123");

        assertTrue(loginPage.hasError(), "Должна быть ошибка авторизации");
    }

}