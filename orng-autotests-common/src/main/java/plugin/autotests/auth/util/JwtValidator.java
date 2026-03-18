package plugin.autotests.auth.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Base64;
import java.util.regex.Pattern;

public final class JwtValidator {

    private static final Pattern BASE64URL_NO_PAD = Pattern.compile("^[A-Za-z0-9_-]+$");

    private static final Base64.Decoder B64URL = Base64.getUrlDecoder();

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private JwtValidator() {
    }

    /**
     * Строго проверяет, что строка выглядит как подписанный JWT (JWS) в Compact form:
     * BASE64URL(header).BASE64URL(payload).BASE64URL(signature)
     *
     * Проверяет:
     * - ровно 3 части и ровно 2 точки
     * - части содержат только [A-Za-z0-9_-] (без '=', '+', '/', пробелов, переносов строк)
     * - все 3 части непустые (т.к. ожидаем подписанный токен)
     * - header и payload декодируются как base64url
     * - header и payload являются валидным UTF-8 JSON-объектом
     * - в header есть строковое поле "alg" и оно не "none"
     */
    public static boolean validateJwt(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }

        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if (c > 0x7F) {
                return false;
            }
            if (c <= 0x20 || Character.isWhitespace(c)) {
                return false;
            }
        }

        int dot1 = token.indexOf('.');
        if (dot1 <= 0) {
            return false;
        }

        int dot2 = token.indexOf('.', dot1 + 1);
        if (dot2 <= dot1 + 1) {
            return false;
        }

        if (token.indexOf('.', dot2 + 1) != -1) {
            return false;
        }
        if (dot2 >= token.length() - 1) {
            return false;
        }

        String h = token.substring(0, dot1);
        String p = token.substring(dot1 + 1, dot2);
        String s = token.substring(dot2 + 1);

        if (!isBase64UrlNoPad(h) || !isBase64UrlNoPad(p) || !isBase64UrlNoPad(s)) {
            return false;
        }

        byte[] headerBytes = decodeBase64Url(h);
        byte[] payloadBytes = decodeBase64Url(p);
        byte[] sigBytes = decodeBase64Url(s);
        if (headerBytes == null || payloadBytes == null || sigBytes == null) {
            return false;
        }

        JsonNode headerJson = parseJsonObject(headerBytes);
        JsonNode payloadJson = parseJsonObject(payloadBytes);
        if (headerJson == null || payloadJson == null) {
            return false;
        }

        JsonNode alg = headerJson.get("alg");
        if (alg == null || !alg.isTextual()) {
            return false;
        }
        if ("none".equalsIgnoreCase(alg.asText())) {
            return false;
        }

        return true;
    }

    private static boolean isBase64UrlNoPad(String part) {
        if (part == null || part.isEmpty()) {
            return false;
        }
        if (part.indexOf('=') >= 0) {
            return false;
        }
        return BASE64URL_NO_PAD.matcher(part).matches();
    }

    private static byte[] decodeBase64Url(String part) {
        try {
            return B64URL.decode(part);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static JsonNode parseJsonObject(byte[] jsonBytes) {
        try {
            JsonNode node = MAPPER.readTree(jsonBytes);
            return (node != null && node.isObject()) ? node : null;
        } catch (Exception e) {
            return null;
        }
    }

}
