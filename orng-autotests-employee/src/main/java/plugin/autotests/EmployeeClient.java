package plugin.autotests;

import org.springframework.cloud.openfeign.*;

import plugin.autotests.config.FeignConfig;
import plugin.orng.employee.api.*;

@FeignClient(
    name = "EmployeeClient",
    url = "${orng.employee.url}",
    configuration = FeignConfig.class)
public interface EmployeeClient extends EmployeeApi {

}
