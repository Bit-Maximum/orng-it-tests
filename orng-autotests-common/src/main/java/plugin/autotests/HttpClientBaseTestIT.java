package plugin.autotests;

import java.net.*;
import java.net.http.*;

import com.fasterxml.jackson.databind.*;
import io.qameta.allure.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.*;

import plugin.autotests.auth.util.*;

@SpringBootTest
public abstract class HttpClientBaseTestIT {

    @Autowired
    private HttpClient httpClient;

    @Autowired
    private AuthContext authUser;

    protected abstract String getBaseUrl();

    protected void login(AuthRole role) {
        authUser.login(role);
    }

    protected HttpRequest.Builder baseRequest(String fullUrl) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(URI.create(fullUrl))
            .header("Content-Type", "application/json")
            .header("Accept", "application/json");

        String token = authUser.getAccessToken();
        if (token != null) {
            builder.header("Authorization", "Bearer " + token);
        }

        return builder;
    }

    protected HttpResponse<String> get(String path) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        HttpRequest request = baseRequest(fullUrl)
            .GET()
            .build();

        return sendWithRefreshToken(request, "GET " + path);
    }

    protected HttpResponse<String> getWithUrl(String url, String path) throws Exception {
        String fullUrl = buildFullUrl(url, path);

        HttpRequest request = baseRequest(fullUrl)
            .GET()
            .build();

        return sendWithRefreshToken(request, "GET " + path);
    }

    protected HttpResponse<String> getWithoutAuth(String path) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(fullUrl))
            .GET()
            .header("Content-Type", "application/json")
            .build();

        Allure.addAttachment("Request URL", request.uri().toString());
        Allure.addAttachment("Request Headers", request.headers().map().toString());

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString());

        Allure.addAttachment("Response", "application/json", response.body().toString(), ".json");
        return response;
    }

    protected HttpResponse<String> put(String path, Object body) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        String jsonBody = new ObjectMapper().writeValueAsString(body);

        HttpRequest request = baseRequest(fullUrl)
            .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        return sendWithRefreshToken(request, "PUT " + path);
    }

    protected HttpResponse<String> putWithoutAuth(String path, Object body) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        String jsonBody = new ObjectMapper().writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(fullUrl))
            .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
            .header("Content-Type", "application/json")
            .build();

        Allure.addAttachment("Request URL", request.uri().toString());
        Allure.addAttachment("Request Headers", request.headers().map().toString());

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString());

        Allure.addAttachment("Response", "application/json", response.body().toString(), ".json");
        return response;
    }

    protected HttpResponse<String> post(String path, Object body) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        String jsonBody = new ObjectMapper().writeValueAsString(body);

        HttpRequest request = baseRequest(fullUrl)
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .build();

        return sendWithRefreshToken(request, "POST " + path);
    }

    protected HttpResponse<String> postWithoutAuth(String path, Object body) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        String jsonBody = new ObjectMapper().writeValueAsString(body);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(fullUrl))
            .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
            .header("Content-Type", "application/json")
            .build();

        Allure.addAttachment("Request URL", request.uri().toString());
        Allure.addAttachment("Request Headers", request.headers().map().toString());

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString());

        Allure.addAttachment("Response", "application/json", response.body().toString(), ".json");
        return response;
    }

    protected HttpResponse<String> delete(String path) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        HttpRequest request = baseRequest(fullUrl)
            .DELETE()
            .build();

        return sendWithRefreshToken(request, "DELETE " + path);
    }

    protected HttpResponse<String> deleteWithoutAuth(String path) throws Exception {
        String fullUrl = buildFullUrl(getBaseUrl(), path);

        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(fullUrl))
            .DELETE()
            .header("Content-Type", "application/json")
            .build();

        Allure.addAttachment("Request URL", request.uri().toString());
        Allure.addAttachment("Request Headers", request.headers().map().toString());

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        );

        Allure.addAttachment(
            "Response",
            "application/json",
            response.body(),
            ".json"
        );

        return response;
    }

    protected HttpResponse<String> sendWithRefreshToken(
        HttpRequest request,
        String headers
    ) throws Exception {
        HttpResponse<String> response = sendRequest(request, headers);
        if (response.statusCode() == 401) {
            Allure.addAttachment("Auth", "401 -> refresh token");

            authUser.refreshToken();

            HttpRequest retryRequest = rebuildRequestWithNewToken(request);

            response = sendRequest(
                retryRequest,
                headers + "(retry)"
            );
        }

        return response;
    }

    protected HttpResponse<String> sendRequest(
        HttpRequest request,
        String headers
    ) throws Exception {
        Allure.addAttachment("Request URL", request.uri().toString());
        Allure.addAttachment("Request Headers", request.headers().map().toString());

        HttpResponse<String> response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString());

        Allure.addAttachment("Response", "application/json", response.body().toString(), ".json");

        if (response.statusCode() == 502) {
            throw new IllegalStateException(
                "Получен 502 Bad Gateway\n" +
                "URL: " + request.uri() + "\n" +
                "Response body:\n" + response.body()
            );
        } else if (response.statusCode() == 405) {
            throw new IllegalStateException(
                "Получен 405\n" +
                "URL: " + request.uri() + "\n" +
                "Response body:\n" + response.body()
            );
        }

        return response;
    }

    protected HttpRequest rebuildRequestWithNewToken(
        HttpRequest oldRequest
    ) {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
            .uri(oldRequest.uri())
            .method(
                oldRequest.method(),
                oldRequest.bodyPublisher()
                    .orElse(HttpRequest.BodyPublishers.noBody())
            );

        oldRequest.headers().map().forEach((key, values) -> {
            if (!key.equalsIgnoreCase("Authorization")) {
                values.forEach(v -> builder.header(key, v));
            }
        });

        builder.header(
            "Authorization",
            "Bearer " + authUser.getAccessToken()
        );

        return builder.build();
    }

    protected String buildFullUrl(String baseUrl, String path) {
        String cleanBaseUrl = baseUrl.endsWith("/")
            ? baseUrl.substring(0, baseUrl.length() - 1)
            : baseUrl;
        String cleanPath = path.startsWith("/") ? path : "/" + path;

        return cleanBaseUrl + cleanPath;
    }

    protected void logout() {
        authUser.logout();
    }

}
