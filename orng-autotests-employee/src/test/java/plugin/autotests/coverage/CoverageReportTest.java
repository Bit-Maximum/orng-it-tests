package plugin.autotests.coverage;

import io.qameta.allure.*;

@Epic("Покрытие")
@Feature("orng-employee-service")
public class CoverageReportTest extends BaseCoverageReportTest {

    @Override
    protected String getZephyrFolder() {
        return "/API тесты/orng-employee";
    }

}
