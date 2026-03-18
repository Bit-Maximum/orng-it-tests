package plugin.autotests.ui.config;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

@Configuration
@EnableConfigurationProperties(SeleniumProperties.class)
public class SeleniumConfig {

    @Bean(destroyMethod = "quit")
    public WebDriver webDriver(SeleniumProperties props) throws MalformedURLException {

        ChromeOptions options = new ChromeOptions();

        if (props.isHeadless()) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        WebDriver driver;

        if (props.getRemoteUrl() != null && !props.getRemoteUrl().isBlank()) {
            String fullUrl = props.getRemoteUrl().replaceAll("/+$", "") + "/wd/hub";
            System.out.println(">>> Connecting to Selenium at: " + fullUrl);
            driver = new RemoteWebDriver(new URL(fullUrl), options);
        } else {
            System.out.println(">>> Using local ChromeDriver");
            driver = new ChromeDriver(options);
        }

        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(props.getSlowMo()));
        driver.manage().window().maximize();

        return driver;
    }

}
