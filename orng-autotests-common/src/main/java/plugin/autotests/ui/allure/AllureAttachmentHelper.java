package plugin.autotests.ui.allure;

import io.qameta.allure.Attachment;
import org.openqa.selenium.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.stream.Collectors;

import org.openqa.selenium.logging.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.time.ZoneId;
import java.util.*;

public final class AllureAttachmentHelper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String DOMAIN_SUFFIX = "orng.atbplugin.tech";

    private static final Set<String> ENVIRONMENTS = Set.of("test", "dev", "demo");

    private AllureAttachmentHelper() {
    }

    @Attachment(value = "{name}", type = "image/png")
    public static byte[] screenshot(String name, WebDriver driver) {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    public static byte[] screenshot(WebDriver driver) {
        String ts = LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("HH-mm-ss"));
        return screenshot("Screenshot_" + ts, driver);
    }

    @Attachment(value = "{name}", type = "image/png")
    public static byte[] elementScreenshot(String name, WebElement element) {
        return element.getScreenshotAs(OutputType.BYTES);
    }

    @Attachment(value = "Page source", type = "text/html")
    public static String pageSource(WebDriver driver) {
        return driver.getPageSource();
    }

    @Attachment(value = "Browser console logs", type = "text/plain")
    public static String browserLogs(WebDriver driver) {
        try {
            LogEntries logs = driver.manage().logs().get(LogType.BROWSER);
            if (logs.getAll().isEmpty()) {
                return "JS-ошибок нет";
            }
            return logs.getAll().stream()
                .map(e -> String.format("[%s] %s", e.getLevel(), e.getMessage()))
                .collect(Collectors.joining("\n"));
        } catch (Exception e) {
            return "Не удалось получить логи: " + e.getMessage();
        }
    }

    @Attachment(value = "Network log", type = "text/plain")
    public static String networkLogs(WebDriver driver) {
        try {
            LogEntries perfLogs = driver.manage().logs().get(LogType.PERFORMANCE);

            Map<String, String> requestMethods = new HashMap<>();
            List<String> lines = new ArrayList<>();

            List<LogEntry> allEntries = perfLogs.getAll();

            for (LogEntry entry : allEntries) {
                try {
                    JsonNode root = MAPPER.readTree(entry.getMessage());
                    JsonNode message = root.get("message");
                    String method = message.get("method").asText();

                    if ("Network.requestWillBeSent".equals(method)) {
                        JsonNode params = message.get("params");
                        String requestId = params.get("requestId").asText();
                        String httpMethod = params.get("request")
                            .get("method").asText();
                        requestMethods.put(requestId, httpMethod);
                    }
                } catch (Exception ignored) {
                    // empty
                }
            }

            for (LogEntry entry : allEntries) {
                try {
                    JsonNode root = MAPPER.readTree(entry.getMessage());
                    JsonNode message = root.get("message");
                    String eventMethod = message.get("method").asText();

                    if ("Network.responseReceived".equals(eventMethod)) {
                        JsonNode params = message.get("params");
                        JsonNode response = params.get("response");

                        String url = response.get("url").asText();
                        int status = response.get("status").asInt();
                        String mimeType = response.has("mimeType")
                            ? response.get("mimeType").asText() : "";

                        if (!isRelevantUrl(url, mimeType)) {
                            continue;
                        }

                        String requestId = params.get("requestId").asText();
                        String httpMethod = requestMethods
                            .getOrDefault(requestId, "???");

                        String timestamp = formatTimestamp(entry.getTimestamp());
                        String shortUrl = shortenUrl(url);

                        lines.add(String.format(
                            "%s %d  %s %s",
                            timestamp, status, httpMethod, shortUrl
                        ));
                    }
                } catch (Exception ignored) {
                    // empty
                }
            }

            if (lines.isEmpty()) {
                return "Сетевых запросов не зафиксировано";
            }

            return String.join("\n", lines);

        } catch (Exception e) {
            return "Не удалось получить network-логи: " + e.getMessage();
        }
    }

    private static boolean isRelevantUrl(String url, String mimeType) {

        if (url.endsWith(".js") || url.endsWith(".css")) {
            return false;
        }
        if (url.endsWith(".png") || url.endsWith(".jpg") || url.endsWith(".svg")) {
            return false;
        }
        if (url.endsWith(".woff") || url.endsWith(".woff2") || url.endsWith(".ttf")) {
            return false;
        }
        if (url.endsWith(".map")) {
            return false;
        }
        if (url.contains("favicon")) {
            return false;
        }
        if (url.startsWith("data:")) {
            return false;
        }

        return true;
    }

    private static String shortenUrl(String url) {
        try {
            java.net.URL parsed = new java.net.URL(url);
            String host = parsed.getHost();
            String path = parsed.getPath();
            String query = parsed.getQuery();
            String pathWithQuery = query != null ? path + "?" + query : path;

            if (!host.endsWith(DOMAIN_SUFFIX)) {
                return host + pathWithQuery;
            }

            String remainder = host.substring(0, host.length() - DOMAIN_SUFFIX.length())
                .replaceAll("\\.$", "");

            if (remainder.isEmpty()) {
                return pathWithQuery;
            }

            String[] parts = remainder.split("\\.");

            if (parts.length == 1 && ENVIRONMENTS.contains(parts[0])) {
                return pathWithQuery;
            }

            if (parts.length == 2 && ENVIRONMENTS.contains(parts[1])) {
                return "[" + parts[0] + "] " + pathWithQuery;
            }

            return "[" + remainder + "] " + pathWithQuery;

        } catch (Exception e) {
            return url;
        }
    }

    private static String formatTimestamp(long millis) {
        return LocalDateTime.ofInstant(
            Instant.ofEpochMilli(millis), ZoneId.systemDefault()
        ).format(DateTimeFormatter.ofPattern("HH:mm:ss.SSS"));
    }

}
