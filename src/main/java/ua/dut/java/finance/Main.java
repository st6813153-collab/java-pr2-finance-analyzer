package ua.dut.java.finance;

import ua.dut.java.finance.analysis.TransactionAnalyzer;
import ua.dut.java.finance.io.ClasspathDataSource;
import ua.dut.java.finance.io.TransactionCSVReader;
import ua.dut.java.finance.io.UrlDataSource;
import ua.dut.java.finance.model.Transaction;
import ua.dut.java.finance.report.TransactionReportGenerator;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Головний клас: лише завантажує дані та викликає статичні методи аналізу і звітування.
 * Жодного {@code new TransactionAnalyzer(...)} — усі три службові класи абстрактні.
 */
public class Main {
    private static final String FILE_URL = "https://informer.com.ua/dut/java/pr2.csv";

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        List<Transaction> transactions = loadTransactions();
        System.out.println("Прочитано транзакцій: " + transactions.size());
        System.out.println();

        // Задача 2. Загальний баланс
        double totalBalance = TransactionAnalyzer.calculateTotalBalance(transactions);
        TransactionReportGenerator.printBalanceReport(totalBalance);

        // Задача 3. Кількість транзакцій за місяць
        for (String monthYear : List.of("12-2023", "01-2024")) {
            int count = TransactionAnalyzer.countTransactionsByMonth(transactions, monthYear);
            TransactionReportGenerator.printTransactionsCountByMonth(monthYear, count);
        }
        System.out.println();

        // Задача 5. 10 найбільших витрат
        List<Transaction> topExpenses = TransactionAnalyzer.findTopExpenses(transactions);
        TransactionReportGenerator.printTopExpensesReport(topExpenses);
        System.out.println();

        // Самостійна: найбільша і найменша витрата за період
        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 31);
        Optional<Transaction> largest = TransactionAnalyzer.findLargestExpense(transactions, from, to);
        Optional<Transaction> smallest = TransactionAnalyzer.findSmallestExpense(transactions, from, to);
        TransactionReportGenerator.printExpenseRangeReport(from, to, largest, smallest);
        System.out.println();

        // Самостійна: текстові звіти з '*'
        TransactionReportGenerator.printCategoryChart(TransactionAnalyzer.expensesByCategory(transactions));
        System.out.println();
        TransactionReportGenerator.printMonthlyChart(TransactionAnalyzer.expensesByMonth(transactions));
    }

    /** Спершу пробуємо URL, а якщо мережі немає — читаємо копію файлу з ресурсів. */
    private static List<Transaction> loadTransactions() {
        try {
            return TransactionCSVReader.readTransactions(new UrlDataSource(FILE_URL));
        } catch (UncheckedIOException e) {
            System.out.println("Не вдалося завантажити " + FILE_URL + " — використовуємо локальну копію pr2.csv");
            return TransactionCSVReader.readTransactions(new ClasspathDataSource("pr2.csv"));
        }
    }
}
