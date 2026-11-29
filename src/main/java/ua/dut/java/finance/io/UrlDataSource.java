package ua.dut.java.finance.io;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Читання рядків за URL (наприклад, https://informer.com.ua/dut/java/pr2.csv). */
public class UrlDataSource implements DataSource {
    private final String url;

    public UrlDataSource(String url) {
        this.url = url;
    }

    @Override
    public List<String> readLines() throws IOException {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(URI.create(url).toURL().openStream(), StandardCharsets.UTF_8))) {
            return br.lines().toList();
        }
    }

    @Override
    public String toString() {
        return "URL " + url;
    }
}
