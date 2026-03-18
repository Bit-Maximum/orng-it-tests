package plugin.autotests.config;

import feign.*;
import org.springframework.context.annotation.*;

public class AuthFeignConfig extends FeignConfig {

    @Bean
    public RequestInterceptor stripDuplicateAuthPrefix() {
        return template -> {
            String path = template.url();
            if (path.startsWith("/auth")) {
                String fixed = path.replaceFirst("^/auth", "");
                if (fixed.isEmpty())  {
                    fixed = "/";
                }
                template.uri(fixed);
            }
        };
    }

}
