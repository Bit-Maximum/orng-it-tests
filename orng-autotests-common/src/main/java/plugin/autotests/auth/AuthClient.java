package plugin.autotests.auth;

import org.springframework.cloud.openfeign.FeignClient;

import plugin.autotests.config.*;
import plugin.orng.auth.api.AuthApi;

@FeignClient(
    name = "AuthClient",
    url = "${orng.auth.url}",
    configuration = AuthFeignConfig.class
)
public interface AuthClient extends AuthApi {

}
