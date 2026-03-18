package plugin.autotests.factory;

import java.security.SecureRandom;
import java.util.UUID;

public final class AuthDataFactory {

    private static final SecureRandom RND = new SecureRandom();

    public static final String INVALID_TOKEN = "Bearer invalid.token.value";

    private static final String USER_PREFIX = "qa_auto_";

    private AuthDataFactory() {
    }

    public static String uniqueUsername() {
        String raw = USER_PREFIX + UUID.randomUUID();
        return raw.length() <= 128 ? raw : raw.substring(0, 128);
    }

    /**
     * Создание пароля:
     * - длина >= 8
     * - длина <= 255
     * - содержит буквы/цифры/символы
     */
    public static String password(int length) {
        int len = Math.max(8, Math.min(255, length));
        String base = "Qa1_";
        StringBuilder sb = new StringBuilder(len);
        sb.append(base);
        while (sb.length() < len) {
            sb.append(randomChar());
        }
        return sb.substring(0, len);
    }

    public static String validPasswordDefault() {
        return password(32);
    }

    private static char randomChar() {
        String alphabet = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_-.";
        return alphabet.charAt(RND.nextInt(alphabet.length()));
    }

}

