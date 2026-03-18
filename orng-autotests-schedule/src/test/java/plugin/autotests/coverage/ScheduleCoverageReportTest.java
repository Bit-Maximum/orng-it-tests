package plugin.autotests.coverage;

import io.qameta.allure.*;

@Epic("Покрытие")
@Feature("orng-schedule-service")
public class ScheduleCoverageReportTest extends BaseCoverageReportTest {

    @Override
    protected String getZephyrFolder() {
        return "/API тесты/orng-schedule";
    }

}
