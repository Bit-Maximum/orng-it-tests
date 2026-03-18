package plugin.autotests.auth;

import io.qameta.allure.*;
import io.qameta.allure.junit5.AllureJunit5;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;

import plugin.autotests.allure.AllureEnvironmentExtension;
import plugin.autotests.auth.dto.AuthenticationResponseDto;
import plugin.autotests.auth.dto.LoginRequestDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import plugin.autotests.config.AutotestsConfig;
import plugin.autotests.config.CommonConfig;
import plugin.autotests.filter.*;
import plugin.autotests.factory.*;

import static io.restassured.RestAssured.given;

@SpringBootTest(classes = CommonConfig.class)
@ExtendWith({AllureJunit5.class, AllureEnvironmentExtension.class})
public abstract class BaseFeatureIT {

    @Autowired
    private AutotestsConfig config;

    private AuthenticationResponseDto tokensForCleanup;

    @Autowired
    private CommonTestDataFactory testData;

    protected CommonTestDataFactory getTestData() {
        return testData;
    }

    @BeforeEach
    void setup() {
        RestAssured.baseURI = getBaseUrl();
        RestAssured.replaceFiltersWith(new AllureTraceIdFilter());
    }

    protected AutotestsConfig getConfig() {
        return config;
    }

    protected abstract String getBaseUrl();

    protected void setTokensForCleanup(AuthenticationResponseDto tokens) {
        this.tokensForCleanup = tokens;
    }

    protected AuthenticationResponseDto login(String username, String password) {
        AuthenticationResponseDto response = Allure.step(
            "Авторизация пользователя [" + username + "]", () -> given()
                .spec(requestSpec())
                .baseUri(config.getAuth().getUrl())
                .body(new LoginRequestDto(username, password))
                .post("/login")
                .then()
                .statusCode(200)
                .extract().as(AuthenticationResponseDto.class)
        );

        this.tokensForCleanup = response;

        return response;
    }

    protected RequestSpecification requestSpec() {
        return new RequestSpecBuilder()
            .setContentType(ContentType.JSON)
            .setAccept(ContentType.JSON)
            .addFilter(new AllureRestAssured())
            .log(LogDetail.ALL)
            .build();
    }

    protected RequestSpecification authSpec(String accessToken) {
        return requestSpec().header("Authorization", "Bearer " + accessToken);
    }

    @AfterEach
    void tearDown() {
        AllureTraceIdFilter.reset();
        if (tokensForCleanup != null && tokensForCleanup.getAccessToken() != null) {
            try {
                Allure.step(
                    "Выход из всех сессий", () -> given()
                        .spec(authSpec(tokensForCleanup.getAccessToken()))
                        .baseUri(config.getAuth().getUrl())
                        .post("/logout/all")
                        .then()
                        .log().ifValidationFails()
                );
            } catch (Exception ignore) {
                // ignore
            }
            tokensForCleanup = null;
        }
    }

}
