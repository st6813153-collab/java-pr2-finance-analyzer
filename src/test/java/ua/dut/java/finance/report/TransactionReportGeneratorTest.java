package ua.dut.java.finance.report;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Текстові звіти з символами '*'")
class TransactionReportGeneratorTest {

    @ParameterizedTest(name = "{0} грн при * = {1} -> {2} зірочок")
    @CsvSource({"1000, 1000, 1", "1001, 1000, 2", "999, 1000, 1", "12350, 1000, 13", "0, 1000, 0", "500, 100, 5"})
    @DisplayName("Кількість зірочок (округлення вгору)")
    void starsCount(double amount, double unit, int expected) {
        assertEquals(expected, TransactionReportGenerator.stars(amount, unit).length());
    }

    @Test
    @DisplayName("Діаграма містить заголовок, назви, суми і зірочки")
    void chartContent() {
        Map<String, Double> data = new LinkedHashMap<>();
        data.put("Сільпо", 2500.0);
        data.put("Аптека", 700.0);
        String chart = TransactionReportGenerator.buildChart("Тест", data, 1000);
        assertTrue(chart.startsWith("Тест (* = 1000 грн):"));
        assertTrue(chart.contains("Сільпо"));
        assertTrue(chart.contains("2500,00") || chart.contains("2500.00"));
        assertTrue(chart.contains("| ***\n") || chart.contains("| ***" + System.lineSeparator()));
        assertTrue(chart.indexOf("Сільпо") < chart.indexOf("Аптека"), "Порядок рядків збережено");
    }

    @Test
    @DisplayName("Одиниця діаграми має бути додатною")
    void invalidUnit() {
        assertThrows(IllegalArgumentException.class, () -> TransactionReportGenerator.stars(100, 0));
    }
}
