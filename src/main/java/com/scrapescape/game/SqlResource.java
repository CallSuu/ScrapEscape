package com.scrapescape.game;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;

final class SqlResource {
    private SqlResource() {}

    static String load(String filename) {
        String path = "sql/" + filename;
        try (var input = new ClassPathResource(path).getInputStream()) {
            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8).strip();
            if (sql.isEmpty()) {
                throw new IllegalStateException("Empty SQL resource: " + path);
            }
            return sql;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read SQL resource: " + path, e);
        }
    }
}
