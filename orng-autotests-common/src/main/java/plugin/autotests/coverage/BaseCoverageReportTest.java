package plugin.autotests.coverage;

import org.junit.jupiter.api.*;

import plugin.autotests.coverage.util.SourceParser;
import plugin.autotests.coverage.util.ZephyrClient;

import java.util.*;

import io.qameta.allure.*;

import static org.junit.jupiter.api.Assertions.*;

public abstract class BaseCoverageReportTest {

    /**
     * Ключ проекта в Zephyr
     */
    private static final String PROJECT_KEY = "ORNG";

    /**
     * Папка с тест-кейсами в Zephyr
     */
    protected abstract String getZephyrFolder();

    /**
     * Минимальный допустимый процент покрытия.
     */
    protected double getMinCoveragePercent() {
        return 75.0;
    }

    /**
     * Корневой путь для сканирования @TmsLink.
     */
    protected String getSourceCodePath() {
        return "./src/test/java";
    }

    @Test
    @DisplayName("Тестовое покрытие")
    void coverageReport() throws Exception {

        String zephyrToken = System.getProperty("zephyr.token");

        if (zephyrToken == null) {
            zephyrToken = System.getenv("ZEPHYR_TOKEN");
        }

        assertNotNull(zephyrToken, "Не задан zephyr token");

        SourceParser parser = new SourceParser();
        Set<String> codedTests = parser.scan(getSourceCodePath());

        ZephyrClient client = new ZephyrClient(zephyrToken);
        Set<String> zephyrTests = client.getTestCasesByProject(
            PROJECT_KEY, getZephyrFolder());

        assertFalse(zephyrTests.isEmpty(), "В Zephyr тест-кейсов не найдено");

        Set<String> covered = new HashSet<>(zephyrTests);
        covered.retainAll(codedTests);

        Set<String> notCovered = new TreeSet<>(zephyrTests);
        notCovered.removeAll(codedTests);

        double percent = (double) covered.size() / zephyrTests.size() * 100;

        Allure.parameter("Всего в Zephyr", zephyrTests.size());
        Allure.parameter("Покрыто", covered.size());
        Allure.parameter("Не покрыто", notCovered.size());
        Allure.parameter("Процент", String.format("%.2f%%", percent));
        Allure.parameter("Порог", String.format("%.2f%%", getMinCoveragePercent()));

        if (!notCovered.isEmpty()) {
            Allure.parameter("Непокрытые тест-кейсы", String.join(", ", notCovered));
        }

        assertTrue(
            percent >= getMinCoveragePercent(),
            String.format(
                "Покрытие %.2f%% ниже допустимого порога %.2f%%. Непокрытые кейсы: %s",
                percent,
                getMinCoveragePercent(),
                String.join(", ", notCovered)
            )
        );
    }

}
