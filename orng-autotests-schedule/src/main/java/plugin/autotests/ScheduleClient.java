package plugin.autotests;

import org.springframework.cloud.openfeign.*;

import plugin.autotests.config.*;
import plugin.orng.schedule.api.*;

@FeignClient(
    name = "ScheduleClient",
    url = "${orng.schedule.url}",
    configuration = FeignConfig.class)
public interface ScheduleClient extends ScheduleApi {

}
