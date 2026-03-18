package plugin.autotests;

import com.fasterxml.jackson.databind.*;
import io.qameta.allure.Allure;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.*;

import org.junit.jupiter.api.*;

import plugin.autotests.auth.util.*;

@SpringBootTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class EmployeeBaseTestIT extends HttpClientBaseTestIT {

    @Autowired
    protected ObjectMapper objectMapper;

    @Value("${orng.employee.url}")
    private String employeeBaseUrl;

    protected JsonNode testEmployees;

    protected JsonNode testPositions;

    @BeforeAll
    void getTestEmployees() throws Exception {
        login(AuthRole.OFFICE_HEAD);
        var response = get("/employees");
        testEmployees = objectMapper.readTree(response.body());
        var responsePositions = get("/positions");
        testPositions = objectMapper.readTree(responsePositions.body());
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
        return employeeBaseUrl;
    }

}
