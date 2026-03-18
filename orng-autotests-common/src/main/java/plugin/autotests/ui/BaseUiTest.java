package plugin.autotests.ui;

import lombok.*;

import org.junit.jupiter.api.*;

import plugin.autotests.factory.*;
import plugin.autotests.ui.allure.*;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.*;
import org.springframework.core.env.*;
import org.springframework.test.context.*;

import java.net.*;

import plugin.autotests.ui.config.*;

@SpringBootTest(classes = SeleniumConfig.class)
@TestPropertySource("classpath:selenium.properties")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseUiTest {

    @Autowired
    @Getter(AccessLevel.PROTECTED)
    private WebDriver driver;

    @Value("${app.base-url}")
    @Getter(AccessLevel.PROTECTED)
    private String baseUrl;

    private final CommonTestDataFactory testData = TestDataProvider.getInstance();

    protected CommonTestDataFactory getTestData() {
        return testData;
    }

    @BeforeEach
    void createPage() {
        driver.manage().deleteAllCookies();
    }

    @AfterEach
    void collectLogs() {
        AllureAttachmentHelper.networkLogs(driver);
        AllureAttachmentHelper.browserLogs(driver);
    }

}
