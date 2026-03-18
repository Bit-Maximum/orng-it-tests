package plugin.autotests.coverage.util;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class ZephyrClient {

    private static final String API_URL = "https://task.atbplugin.tech/rest/atm/1.0/testcase/search";

    private final OkHttpClient client = new OkHttpClient();

    private final String personalAccessToken;

    public ZephyrClient(String personalAccessToken) {
        this.personalAccessToken = personalAccessToken;
    }

    public Set<String> getTestCasesByProject(
        String projectKey,
        String folderPath
    ) throws IOException, JSONException {
        Set<String> testCaseKeys = new HashSet<>();

        String query = "projectKey = \"" + projectKey + "\"";

        if (folderPath != null && !folderPath.isEmpty()) {
            query += " AND folder = \"" + folderPath + "\"";
        }

        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);

        int startAt = 0;
        int maxResults = 100;
        boolean hasMore = true;

        while (hasMore) {
            String url = API_URL + "?query=" + encodedQuery + "&startAt=" + startAt + "&maxResults=" + maxResults;

            System.out.println("Запрос: " + url);

            Request request = new Request.Builder()
                .url(url)
                .header("Authorization", "Bearer " + personalAccessToken)
                .header("Content-Type", "application/json")
                .get()
                .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("Ошибка API (" + response.code() + "): " + response.message());
                }

                String body = response.body().string();

                JSONArray testCases;
                try {
                    testCases = new JSONArray(body);
                } catch (Exception e) {
                    JSONObject obj = new JSONObject(body);
                    throw new IOException("Неизвестный формат ответа от сервера: " + body);
                }

                if (testCases.length() == 0) {
                    hasMore = false;
                } else {
                    for (int i = 0; i < testCases.length(); i++) {
                        String key = testCases.getJSONObject(i).getString("key");
                        testCaseKeys.add(key);
                    }

                    if (testCases.length() < maxResults) {
                        hasMore = false;
                    } else {
                        startAt += maxResults;
                    }
                }
            }
        }

        return testCaseKeys;
    }

}
