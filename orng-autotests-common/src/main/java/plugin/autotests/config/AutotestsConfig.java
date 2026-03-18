package plugin.autotests.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "orng")
public class AutotestsConfig {

    private AuthConfig auth;

    private OfficeConfig office;

    @Data
    public static class AuthConfig {

        private String url;

    }

    @Data
    public static class OfficeConfig {

        private String url;

    }

}
