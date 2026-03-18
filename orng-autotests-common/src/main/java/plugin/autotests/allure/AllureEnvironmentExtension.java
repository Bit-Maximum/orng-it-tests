package plugin.autotests.allure;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import org.springframework.context.*;
import org.springframework.core.env.*;
import org.springframework.test.context.junit.jupiter.*;

public class AllureEnvironmentExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        String resultsDir = System.getProperty("allure.results.directory", "target/allure-results");
        Path envFile = Paths.get(resultsDir, "environment.properties");
        Files.createDirectories(envFile.getParent());

        List<String[]> entries = new ArrayList<>();

        String profile = "n/a";
        String authUrl = "n/a";
        String officeUrl = "n/a";

        try {
            ApplicationContext appContext = SpringExtension.getApplicationContext(context);
            Environment env = appContext.getEnvironment();

            String[] activeProfiles = env.getActiveProfiles();
            profile = activeProfiles.length > 0 ? String.join(", ", activeProfiles) : "default";
            authUrl = env.getProperty("orng.auth.url", "n/a");
            officeUrl = env.getProperty("orng.office.url", "n/a");

        } catch (Exception e) {
            profile = firstNonBlank(
                System.getProperty("spring.profiles.active"),
                System.getenv("SPRING_PROFILES_ACTIVE"),
                "n/a"
            );
            authUrl = firstNonBlank(
                System.getProperty("orng.auth.url"),
                System.getProperty("AUTH_URL"),
                System.getenv("AUTH_URL"),
                "n/a"
            );
            officeUrl = firstNonBlank(
                System.getProperty("orng.office.url"),
                System.getenv("OFFICE_URL"),
                "n/a"
            );
        }

        entries.add(new String[]{"Profile", profile});
        entries.add(new String[]{"Auth.URL", authUrl});
        entries.add(new String[]{"Office.URL", officeUrl});
        entries.add(new String[]{"Java", System.getProperty("java.version")});
        entries.add(new String[]{"OS", System.getProperty("os.name") + " " + System.getProperty(
            "os.version")});

        try (BufferedWriter writer = Files.newBufferedWriter(envFile)) {
            for (String[] entry : entries) {
                writer.write(entry[0] + "=" + entry[1]);
                writer.newLine();
            }
        }

    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                return v;
            }
        }
        return "n/a";
    }

}
