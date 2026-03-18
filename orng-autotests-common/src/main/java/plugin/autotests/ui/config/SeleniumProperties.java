package plugin.autotests.ui.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "selenium")
public class SeleniumProperties {

    private String remoteUrl = "";

    private String baseUrl = "";

    private boolean headless = true;

    private int slowMo = 0;

}
