package ua.dut.java.finance.io;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Читання рядків з файлу в ресурсах проекту (src/main/resources). */
public class ClasspathDataSource implements DataSource {
    private final String resourceName;

    public ClasspathDataSource(String resourceName) {
        this.resourceName = resourceName;
    }

    @Override
    public List<String> readLines() throws IOException {
        InputStream in = ClasspathDataSource.class.getClassLoader().getResourceAsStream(resourceName);
        if (in == null) {
            throw new FileNotFoundException("Ресурс не знайдено: " + resourceName);
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            return br.lines().toList();
        }
    }

    @Override
    public String toString() {
        return "ресурс " + resourceName;
    }
}
