package plugin.autotests;

import com.fasterxml.jackson.databind.*;
import io.qameta.allure.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.*;

import org.junit.jupiter.api.*;

import plugin.autotests.auth.util.*;
import plugin.autotests.config.*;
import plugin.autotests.factory.*;

@SpringBootTest(classes = CommonConfig.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ScheduleBaseTestIT extends HttpClientBaseTestIT {

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected CommonTestDataFactory testData;

    @Value("${orng.schedule.url}")
    private String scheduleBaseUrl;

    @Value("${orng.office.url}")
    protected String officeBaseUrl;

    @Value("${orng.employee.url}")
    protected String employeeBaseUrl;

    protected JsonNode testShifts;

    @BeforeAll
    void getTestShifts() throws Exception {
        login(AuthRole.OFFICE_HEAD);
        var officeByHead = getWithUrl(
            officeBaseUrl,
            "/offices/by-head/" + testData.officeIdByAdmin1());
        var json = objectMapper.readTree(officeByHead.body());
        var id = json.get("headId");
        if (id.asText().equals(testData.officeIdByAdmin1())) {
            var response = get("/shifts?officeId=" + json.get("id"));
            testShifts = objectMapper.readTree(response.body());
        } else {
            throw new IllegalStateException("Ожидаемый headId " + testData.officeIdByAdmin1()
                                            + " не совпал с полученным из API: " + id);
        }
        logout();
    }

    @BeforeEach
    void setUp(TestInfo testInfo) {
        Allure.addAttachment("Test Class", testInfo.getTestClass().get().getSimpleName());
    }

    @AfterEach
    void tearDown() {
        logout();
    }

    @Override
    protected String getBaseUrl() {
        return scheduleBaseUrl;
    }

}
