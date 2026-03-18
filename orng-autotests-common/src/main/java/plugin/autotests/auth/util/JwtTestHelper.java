package plugin.autotests.auth.util;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.KeyFactory;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;

import com.fasterxml.jackson.databind.*;

public class JwtTestHelper {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final String JWT_PRIVATE_KEY = "jwt.signing.private-key";

    /**
     * Парсит payload токена БЕЗ проверки подписи.
     */
    public static Claims getClaimsFromTokenUnsafe(String token) {
        try {
            String[] splitToken = token.split("\\.");
            if (splitToken.length < 2) {
                throw new IllegalArgumentException("Invalid JWT format");
            }

            String payload = new String(
                Base64.getUrlDecoder().decode(splitToken[1]),
                StandardCharsets.UTF_8);

            Map<String, Object> map = MAPPER.readValue(payload, Map.class);
            return Jwts.claims().add(map).build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse token claims", e);
        }
    }

    public static Map<String, Object> getClaimsAsMutableMap(String token) {
        return new HashMap<>(parseTokenToMap(token));
    }

    private static Map<String, Object> parseTokenToMap(String token) {
        try {
            String[] splitToken = token.split("\\.");
            if (splitToken.length < 2) {
                throw new IllegalArgumentException("Invalid JWT");
            }

            String payloadJson = new String(
                Base64.getUrlDecoder().decode(splitToken[1]),
                StandardCharsets.UTF_8);
            return MAPPER.readValue(payloadJson, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Error parsing token payload", e);
        }
    }

    /**
     * Создает токен с заголовком {"alg": "none"}.
     */
    public static String createTokenWithNoneAlg(Map<String, Object> claims) {
        try {
            String headerJson = "{\"alg\":\"none\",\"typ\":\"JWT\"}";
            String headerBase64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));

            String payloadJson = MAPPER.writeValueAsString(claims);
            String payloadBase64 = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));

            return headerBase64 + "." + payloadBase64 + ".";
        } catch (Exception e) {
            throw new RuntimeException("Error creating none-alg token", e);
        }
    }

    /**
     * Создает токен, подписанный случайно сгенерированным ключом.
     */
    public static String createTokenSignedWithWrongKey(Map<String, Object> claims) {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            KeyPair wrongKeyPair = kpg.generateKeyPair();

            return Jwts.builder()
                .header().type("JWT").and()
                .claims(claims)
                .signWith(wrongKeyPair.getPrivate(), Jwts.SIG.RS256)
                .compact();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Читает RSA Private Key из строки
     */
    public static PrivateKey loadPrivateKey(String privateKeyContent) {
        try {
            String cleanKey = privateKeyContent
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", "");

            byte[] keyBytes = Base64.getDecoder().decode(cleanKey);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            return kf.generatePrivate(spec);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось загрузить приватный ключ для тестов", e);
        }
    }

}
