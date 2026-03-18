package plugin.autotests.factory;

import org.springframework.core.env.AbstractEnvironment;

public final class TestDataProvider {

    private static final CommonTestDataFactory TEST_DATA = new TestStandDataFactory();

    private static final CommonTestDataFactory DEMO_DATA = new DemoStandDataFactory();

    private static CommonTestDataFactory instance;

    private TestDataProvider() {
    }

    public static CommonTestDataFactory getInstance() {
        if (instance == null) {
            instance = resolveInstance();
        }
        return instance;
    }

    private static CommonTestDataFactory resolveInstance() {
        String profile = System.getProperty(AbstractEnvironment.ACTIVE_PROFILES_PROPERTY_NAME);

        if (profile == null || profile.isBlank()) {
            profile = System.getenv("SPRING_PROFILES_ACTIVE");
        }

        System.out.println(">>> [AUTO-TESTS] Current Profile: " + (profile == null ? "DEFAULT (test)" : profile));

        if (profile != null) {
            for (String p : profile.split(",")) {
                if ("demo".equalsIgnoreCase(p.trim())) {
                    System.out.println(">>> [AUTO-TESTS] Switching to DEMO factory");
                    return DEMO_DATA;
                }
            }
        }

        System.out.println(">>> [AUTO-TESTS] Using DEFAULT (test) factory");
        return TEST_DATA;
    }

}
