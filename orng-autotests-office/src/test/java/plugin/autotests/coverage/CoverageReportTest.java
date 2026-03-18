package plugin.autotests.coverage;

import io.qameta.allure.*;

@Epic("orng-office service")
public class CoverageReportTest extends BaseCoverageReportTest {

    @Override
    protected String getZephyrFolder() {
        return "/API тесты/orng-office";
    }

}
