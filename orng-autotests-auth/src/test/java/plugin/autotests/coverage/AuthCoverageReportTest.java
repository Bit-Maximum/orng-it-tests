package plugin.autotests.coverage;

import io.qameta.allure.*;

@Epic("orng-auth service")
public class AuthCoverageReportTest extends BaseCoverageReportTest {

    @Override
    protected String getZephyrFolder() {
        return "/API тесты/orng-auth";
    }

}
