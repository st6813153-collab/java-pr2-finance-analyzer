package ua.dut.java.finance.analysis;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.dut.java.finance.io.ClasspathDataSource;
import ua.dut.java.finance.io.TransactionCSVReader;
import ua.dut.java.finance.model.Transaction;
import ua.dut.java.finance.report.TransactionReportGenerator;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Аналіз транзакцій")
class TransactionAnalyzerTest {

    @Test
    @DisplayName("Задача 2.2: розрахунок загального балансу")
    public void testCalculateTotalBalance() {
        Transaction transaction1 = new Transaction("01-01-2023", 100.0, "Дохід");
        Transaction transaction2 = new Transaction("02-01-2023", -50.0, "Витрата");
        Transaction transaction3 = new Transaction("03-01-2023", 150.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        double result = TransactionAnalyzer.calculateTotalBalance(transactions);

        Assertions.assertEquals(200.0, result, "Розрахунок загального балансу неправильний");
    }

    @Test
    @DisplayName("Задача 3.2: кількість транзакцій за місяць")
    public void testCountTransactionsByMonth() {
        Transaction transaction1 = new Transaction("01-02-2023", 50.0, "Дохід");
        Transaction transaction2 = new Transaction("15-02-2023", -20.0, "Витрата");
        Transaction transaction3 = new Transaction("05-03-2023", 100.0, "Дохід");
        List<Transaction> transactions = Arrays.asList(transaction1, transaction2, transaction3);

        int countFeb = TransactionAnalyzer.countTransactionsByMonth(transactions, "02-2023");
        int countMar = TransactionAnalyzer.countTransactionsByMonth(transactions, "03-2023");

        Assertions.assertEquals(2, countFeb, "Кількість транзакцій за лютий неправильна");
        Assertions.assertEquals(1, countMar, "Кількість транзакцій за березень неправильна");
        Assertions.assertEquals(0, TransactionAnalyzer.countTransactionsByMonth(transactions, "04-2023"));
    }

    @Test
    @DisplayName("Баланс порожнього списку дорівнює 0")
    void emptyBalance() {
        assertEquals(0.0, TransactionAnalyzer.calculateTotalBalance(List.of()), 1e-9);
    }

    @Test
    @DisplayName("10 найбільших витрат: лише витрати, від найбільшої, не більше 10")
    void topExpenses() {
        List<Transaction> list = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            list.add(new Transaction("01-01-2024", -i * 100.0, "Витрата " + i));
            list.add(new Transaction("02-01-2024", i * 1000.0, "Дохід " + i));
        }
        List<Transaction> top = TransactionAnalyzer.findTopExpenses(list);
        assertEquals(10, top.size());
        assertTrue(top.stream().allMatch(t -> t.getAmount() < 0));
        assertEquals(-1500.0, top.get(0).getAmount(), 1e-9);
        assertEquals(-600.0, top.get(9).getAmount(), 1e-9);
        for (int i = 1; i < top.size(); i++) {
            assertTrue(top.get(i - 1).getAmount() <= top.get(i).getAmount(), "Порядок сортування");
        }
    }

    @Test
    @DisplayName("Якщо витрат менше 10 — повертаються всі; без витрат — порожній список")
    void fewerThanTenExpenses() {
        List<Transaction> list = List.of(
                new Transaction("01-01-2024", -5, "A"),
                new Transaction("01-01-2024", 10, "B"),
                new Transaction("01-01-2024", -7, "C"));
        assertEquals(List.of("C", "A"),
                TransactionAnalyzer.findTopExpenses(list).stream().map(Transaction::getDescription).toList());
        assertTrue(TransactionAnalyzer.findTopExpenses(List.of(new Transaction("01-01-2024", 1, "X"))).isEmpty());
        assertTrue(TransactionAnalyzer.findTopExpenses(List.of()).isEmpty());
    }

    @Test
    @DisplayName("10 найбільших витрат у реальному файлі")
    void topExpensesRealFile() {
        List<Transaction> list = TransactionCSVReader.readTransactions(new ClasspathDataSource("pr2.csv"));
        List<Transaction> top = TransactionAnalyzer.findTopExpenses(list);
        assertEquals(10, top.size());
        assertEquals("Інші витрати", top.get(0).getDescription());
        assertEquals(-9100.0, top.get(0).getAmount(), 1e-9);
        assertEquals(-8800.0, top.get(1).getAmount(), 1e-9);
    }

    @Test
    @DisplayName("Найбільша і найменша витрата за період")
    void largestAndSmallestInPeriod() {
        List<Transaction> list = TransactionCSVReader.readTransactions(new ClasspathDataSource("pr2.csv"));
        LocalDate from = LocalDate.of(2023, 12, 1);
        LocalDate to = LocalDate.of(2023, 12, 31);
        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(list, from, to);
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(list, from, to);
        assertEquals("Сільпо", largest.orElseThrow().getDescription());
        assertEquals(-7850.0, largest.get().getAmount(), 1e-9);
        assertEquals("Кав'ярня", smallest.orElseThrow().getDescription());
        assertEquals(-600.0, smallest.get().getAmount(), 1e-9);
    }

    @Test
    @DisplayName("Межі періоду включаються; період без витрат дає порожній результат")
    void periodBoundaries() {
        List<Transaction> list = List.of(new Transaction("10-01-2024", -50, "Межа"));
        LocalDate day = LocalDate.of(2024, 1, 10);
        assertTrue(TransactionAnalyzer.findLargestExpense(list, day, day).isPresent());
        assertTrue(TransactionAnalyzer.findLargestExpense(list, day.plusDays(1), day.plusDays(5)).isEmpty());
    }

    @Test
    @DisplayName("Некоректний період (початок пізніше кінця)")
    void invalidPeriod() {
        assertThrows(IllegalArgumentException.class, () -> TransactionAnalyzer.findLargestExpense(
                List.of(), LocalDate.of(2024, 2, 1), LocalDate.of(2024, 1, 1)));
    }

    @Test
    @DisplayName("Витрати по категоріях: суми, порядок від найбільшої")
    void expensesByCategory() {
        List<Transaction> list = TransactionCSVReader.readTransactions(new ClasspathDataSource("pr2.csv"));
        Map<String, Double> byCategory = TransactionAnalyzer.expensesByCategory(list);
        assertEquals(16300.0, byCategory.get("Подарунки"), 1e-9);
        assertEquals(12350.0, byCategory.get("Сільпо"), 1e-9);
        assertFalse(byCategory.containsKey("Зарплата"), "Доходи не входять у витрати");
        assertEquals("Подарунки", byCategory.keySet().iterator().next());
    }

    @Test
    @DisplayName("Витрати по місяцях у хронологічному порядку")
    void expensesByMonth() {
        List<Transaction> list = TransactionCSVReader.readTransactions(new ClasspathDataSource("pr2.csv"));
        Map<String, Double> byMonth = TransactionAnalyzer.expensesByMonth(list);
        assertEquals(List.of("12-2023", "01-2024"), new ArrayList<>(byMonth.keySet()));
        assertEquals(33400.0, byMonth.get("12-2023"), 1e-9);
        assertEquals(38800.0, byMonth.get("01-2024"), 1e-9);
    }

    @Test
    @DisplayName("Службові класи абстрактні: створити екземпляр неможливо")
    void utilityClassesAreAbstract() {
        assertTrue(Modifier.isAbstract(TransactionAnalyzer.class.getModifiers()));
        assertTrue(Modifier.isAbstract(TransactionCSVReader.class.getModifiers()));
        assertTrue(Modifier.isAbstract(TransactionReportGenerator.class.getModifiers()));
    }
}
