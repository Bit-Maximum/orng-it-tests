package plugin.autotests.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(AutotestsConfig.class)
@ComponentScan(basePackages = "plugin.autotests")
@EnableFeignClients(basePackages = "plugin.autotests")
public class CommonConfig {

}
