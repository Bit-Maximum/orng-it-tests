package plugin.autotests.coverage.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

public class SourceParser {

    private static final Pattern TMS_PATTERN = Pattern.compile(
        "@TmsLink\\s*\\(\\s*\"([^\"]+)\"\\s*\\)");

    public Set<String> scan(String rootPath) throws IOException {
        Set<String> foundKeys = new HashSet<>();

        try (Stream<Path> paths = Files.walk(Paths.get(rootPath))) {
            paths.filter(Files::isRegularFile)
                .filter(p -> p.toString().endsWith(".java"))
                .forEach(p -> foundKeys.addAll(parseFile(p)));
        }
        return foundKeys;
    }

    private Set<String> parseFile(Path path) {
        Set<String> keys = new HashSet<>();
        try {
            String content = Files.readString(path);

            content = content.replaceAll("//.*", "");
            content = content.replaceAll("(?s)/\\*.*?\\*/", "");

            Matcher m = TMS_PATTERN.matcher(content);
            while (m.find()) {
                keys.add(m.group(1));
            }
        } catch (IOException e) {
            System.err.println("Skip file: " + path);
        }
        return keys;
    }

}
