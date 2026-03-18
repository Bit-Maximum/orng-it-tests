package plugin.autotests.develop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import io.qameta.allure.Step;
import io.qameta.allure.junit5.AllureJunit5;

import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import plugin.autotests.allure.AllureEnvironmentExtension;
import plugin.autotests.auth.*;
import plugin.autotests.config.CommonConfig;
import plugin.autotests.factory.*;
import plugin.autotests.steps.AuthSteps;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import java.util.Collection;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

@SpringBootTest(classes = CommonConfig.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ExtendWith({AllureJunit5.class, AllureEnvironmentExtension.class})
public abstract class BaseAuthIT {

    @Autowired
    protected AuthClient authClient;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected CommonTestDataFactory testData;

    protected AuthSteps steps() {
        return new AuthSteps(authClient);
    }

    public static String bearer(String token) {
        return "Bearer " + token;
    }

    @Step("Ожидаем HTTP {expectedStatus}")
    protected FeignException expectFeignStatus(int expectedStatus, ThrowingCallable call) {
        FeignException e = catchThrowableOfType(call, FeignException.class);
        assertThat(e.status()).isEqualTo(expectedStatus);
        return e;
    }

    protected JsonNode readJsonIfAny(FeignException e) {
        try {
            String body = e.contentUTF8();
            if (body == null || body.isBlank()) return null;
            return objectMapper.readTree(body);
        } catch (Exception ex) {
            throw new RuntimeException("Cannot parse error body: " + e.contentUTF8(), ex);
        }
    }

    @Step("Проверка, что получаем Content-Type: JSON")
    protected void assertContentTypeJson(FeignException e) {
        Map<String, Collection<String>> headers = e.responseHeaders();
        assertThat(headers).as("Response headers не должны быть null").isNotNull();

        Collection<String> contentTypes = headers.get("content-type");

        assertThat(contentTypes)
            .as("Заголовок Content-Type отсутствует в ответе: " + headers)
            .isNotNull()
            .isNotEmpty();

        boolean hasJson = contentTypes.stream()
            .anyMatch(val -> val.toLowerCase().contains("json"));

        assertThat(hasJson)
            .as("Ожидали Content-Type с json, но получили: " + contentTypes)
            .isTrue();
    }

    @Step("Проверить, что тело ответа ошибки является JSON")
    protected JsonNode requireJson(FeignException e) {
        assertContentTypeJson(e);

        JsonNode pd = readJsonIfAny(e);
        assertThat(pd)
            .as("Ожидали JSON body с описанием ошибки, но body пустое. Body: " + e.contentUTF8())
            .isNotNull();

        return pd;
    }

    @Step("Проверка контракта ошибок: title={title}")
    protected JsonNode requireProblem(
        FeignException e,
        String instance,
        String title,
        String detail
    ) {
        JsonNode pd = requireJson(e);

        assertThat(pd).isNotNull();
        assertThat(pd.path("instance").asText()).isEqualTo(instance);

        assertThat(pd.path("type").asText()).isNotBlank();
        assertThat(pd.path("title").asText()).isNotBlank();
        assertThat(pd.path("detail").asText()).isNotBlank();

        assertThat(pd.path("type").asText()).isEqualTo("about:blank");
        assertThat(pd.path("title").asText()).isEqualTo(title);
        assertThat(pd.path("detail").asText()).isEqualTo(detail);

        return pd;
    }

    @Step("Проверка поля ответа error: field={field}")
    protected void assertValidationErrorField(JsonNode pd, String field, String expectedMessage) {
        JsonNode errors = pd.path("errors");
        assertThat(errors.isObject())
            .as("errors должен быть JSON object")
            .isTrue();

        assertThat(errors.path(field).asText())
            .as("errors.%s".formatted(field))
            .isEqualTo(expectedMessage);
    }

}
