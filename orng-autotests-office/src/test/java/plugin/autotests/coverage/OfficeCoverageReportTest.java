package plugin.autotests.coverage;

import io.qameta.allure.*;

@Epic("orng-office service")
public class OfficeCoverageReportTest extends BaseCoverageReportTest {

    @Override
    protected String getZephyrFolder() {
        return "/API тесты/orng-office";
    }

}
