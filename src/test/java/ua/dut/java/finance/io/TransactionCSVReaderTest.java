package ua.dut.java.finance.io;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ua.dut.java.finance.analysis.TransactionAnalyzer;
import ua.dut.java.finance.model.Transaction;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Читання даних із CSV")
class TransactionCSVReaderTest {

    @Test
    @DisplayName("Тестовий файл: коректні рядки прочитано, порожні та биті пропущено")
    void readTestFile() {
        List<Transaction> list = TransactionCSVReader.readTransactions(new ClasspathDataSource("test.csv"));
        assertEquals(3, list.size());
        assertEquals(new Transaction("01-02-2023", 50.0, "Дохід"), list.get(0), "BOM на початку файлу прибрано");
        assertEquals(new Transaction("15-02-2023", -20.5, "Аптека"), list.get(1));
        assertEquals(new Transaction("05-03-2023", -100.0, "Сільпо"), list.get(2));
    }

    @Test
    @DisplayName("Реальний файл pr2.csv: 26 транзакцій, баланс 153000")
    void readRealFile() {
        List<Transaction> list = TransactionCSVReader.readTransactions(new ClasspathDataSource("pr2.csv"));
        assertEquals(26, list.size());
        assertEquals(new Transaction("05-12-2023", -7850.0, "Сільпо"), list.get(0));
        assertEquals(new Transaction("30-01-2024", -9100.0, "Інші витрати"), list.get(25));
        assertEquals(153000.0, TransactionAnalyzer.calculateTotalBalance(list), 1e-9);
    }

    @Test
    @DisplayName("Джерело даних можна підмінити лямбдою (рядки в пам'яті)")
    void lambdaDataSource() {
        DataSource inMemory = () -> List.of("10-01-2024,100,Премія", "11-01-2024,-40,Кава");
        List<Transaction> list = TransactionCSVReader.readTransactions(inMemory);
        assertEquals(2, list.size());
        assertEquals("Кава", list.get(1).getDescription());
    }

    @Test
    @DisplayName("Свій парсер для іншого формату (роздільник ';')")
    void customParser() {
        TransactionParser semicolon = line -> {
            String[] v = line.split(";");
            return java.util.Optional.of(new Transaction(v[0], Double.parseDouble(v[1]), v[2]));
        };
        List<Transaction> list = TransactionCSVReader.readTransactions(
                () -> List.of("01-01-2024;-5;Тест"), semicolon);
        assertEquals(-5.0, list.get(0).getAmount(), 1e-9);
    }

    @Test
    @DisplayName("Помилка читання джерела загортається в UncheckedIOException")
    void ioError() {
        DataSource broken = () -> { throw new IOException("немає з'єднання"); };
        assertThrows(UncheckedIOException.class, () -> TransactionCSVReader.readTransactions(broken));
    }

    @Test
    @DisplayName("Неіснуючий ресурс")
    void missingResource() {
        assertThrows(UncheckedIOException.class,
                () -> TransactionCSVReader.readTransactions(new ClasspathDataSource("nope.csv")));
    }

    @ParameterizedTest(name = "\"{0}\" пропускається")
    @ValueSource(strings = {"", "   ", "тільки текст", "01-01-2024,abc,X", "32-01-2024,-1,X", "01-01-2024,-1"})
    @DisplayName("CSV-парсер пропускає некоректні рядки")
    void parserSkipsBadLines(String line) {
        assertTrue(TransactionParser.csv().parse(line).isEmpty());
    }

    @Test
    @DisplayName("Опис з комою читається повністю")
    void descriptionWithComma() {
        Transaction t = TransactionParser.csv().parse("01-01-2024,-1,Кафе, вечеря").orElseThrow();
        assertEquals("Кафе, вечеря", t.getDescription());
    }
}
