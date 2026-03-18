package plugin.autotests.ui.auth;

import io.qameta.allure.Step;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import plugin.autotests.ui.allure.AllureAttachmentHelper;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;

    private final WebDriverWait wait;

    private static final String BASE_URL = "https://test.orng.atbplugin.tech";

    private static final By LOGIN_INPUT =
        By.xpath("//label[text()='Логин']/parent::div//input");

    private static final By PASSWORD_INPUT =
        By.xpath("//label[text()='Пароль']/parent::div//input");

    private static final By LOGIN_BUTTON =
        By.xpath("//button[normalize-space()='Войти']");

    private static final By LOGOUT_BUTTON =
        By.xpath("//button[normalize-space()='Выход']");

    private static final By CONFIRM_LOGOUT_BUTTON =
        By.xpath("//button[normalize-space()='Выйти']");

    private static final By ERROR_MESSAGE = By.xpath(
        "//*[contains(text(),'Неверный логин или пароль')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    @Step("Открыть страницу логина")
    public void open() {
        driver.get(BASE_URL + "/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_INPUT));
        AllureAttachmentHelper.screenshot("Страница логина", driver);
    }

    @Step("Выполнить логин с пользователем: {username}")
    public void login(String username, String password) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_INPUT)).clear();
        driver.findElement(LOGIN_INPUT).sendKeys(username);

        driver.findElement(PASSWORD_INPUT).clear();
        driver.findElement(PASSWORD_INPUT).sendKeys(password);

        driver.findElement(LOGIN_BUTTON).click();

        wait.until(d ->
            !d.findElements(LOGOUT_BUTTON).isEmpty()
            || !d.findElements(ERROR_MESSAGE).isEmpty()
        );

        AllureAttachmentHelper.screenshot("Результат авторизации", driver);
    }

    @Step("Выполнить выход из системы")
    public void logout() {
        WebElement btn = wait.until(
            ExpectedConditions.presenceOfElementLocated(LOGOUT_BUTTON));

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", btn);

        AllureAttachmentHelper.screenshot("Модальное окно подтверждения выхода", driver);

        WebElement confirmBtn = wait.until(
            ExpectedConditions.elementToBeClickable(CONFIRM_LOGOUT_BUTTON));
        js.executeScript("arguments[0].click();", confirmBtn);

        wait.until(ExpectedConditions.visibilityOfElementLocated(LOGIN_BUTTON));

        AllureAttachmentHelper.screenshot("После выхода", driver);
    }

    @Step("Проверить, что пользователь авторизован")
    public boolean isLoggedIn() {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(LOGOUT_BUTTON));
            return true;
        } catch (TimeoutException e) {
            AllureAttachmentHelper.screenshot("Кнопка 'Выход' не найдена", driver);
            return false;
        }
    }

    @Step("Проверить наличие ошибки авторизации")
    public boolean hasError() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE));
            AllureAttachmentHelper.elementScreenshot(
                "Сообщение об ошибке", driver.findElement(ERROR_MESSAGE)
            );
            return true;
        } catch (TimeoutException e) {
            AllureAttachmentHelper.screenshot("Ошибка не появилась", driver);
            return false;
        }
    }

}
