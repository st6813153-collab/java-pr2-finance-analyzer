package ua.dut.java.finance.report;

import ua.dut.java.finance.model.Transaction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Виведення звітів про фінансові транзакції.
 *
 * <p>Абстрактний клас зі статичними методами: генератор звітів не має стану,
 * тому немає потреби створювати його екземпляр у {@code main}.</p>
 */
public abstract class TransactionReportGenerator {
    /** Скільки гривень відповідає одному символу '*'. */
    public static final double DEFAULT_STAR_UNIT = 1000;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public static void printBalanceReport(double totalBalance) {
        System.out.println("Загальний баланс: " + totalBalance);
    }

    public static void printTransactionsCountByMonth(String monthYear, int count) {
        System.out.println("Кількість транзакцій за " + monthYear + ": " + count);
    }

    public static void printTopExpensesReport(List<Transaction> topExpenses) {
        System.out.println("10 найбільших витрат:");
        for (Transaction expense : topExpenses) {
            System.out.println(expense.getDescription() + ": " + expense.getAmount());
        }
    }

    public static void printExpenseRangeReport(LocalDate from, LocalDate to,
                                               Optional<Transaction> largest, Optional<Transaction> smallest) {
        System.out.println("Витрати за період " + from.format(DATE) + " — " + to.format(DATE) + ":");
        System.out.println("  найбільша: " + largest.map(TransactionReportGenerator::describe).orElse("немає витрат"));
        System.out.println("  найменша:  " + smallest.map(TransactionReportGenerator::describe).orElse("немає витрат"));
    }

    public static void printCategoryChart(Map<String, Double> expensesByCategory) {
        System.out.print(buildChart("Витрати по категоріях", expensesByCategory, DEFAULT_STAR_UNIT));
    }

    public static void printMonthlyChart(Map<String, Double> expensesByMonth) {
        System.out.print(buildChart("Витрати по місяцях", expensesByMonth, DEFAULT_STAR_UNIT));
    }

    /**
     * Текстова діаграма: кожен '*' відповідає {@code unit} гривень.
     * Кількість зірочок округлюється вгору, щоб навіть мала витрата мала хоча б одну.
     */
    public static String buildChart(String title, Map<String, Double> data, double unit) {
        StringBuilder sb = new StringBuilder();
        sb.append(title).append(" (* = ").append((long) unit).append(" грн):\n");
        int width = data.keySet().stream().mapToInt(String::length).max().orElse(10);
        for (Map.Entry<String, Double> e : data.entrySet()) {
            sb.append(String.format("  %-" + width + "s %10.2f грн | %s%n",
                    e.getKey(), e.getValue(), stars(e.getValue(), unit)));
        }
        return sb.toString();
    }

    /** Кількість '*' для суми (округлення вгору). */
    public static String stars(double amount, double unit) {
        if (unit <= 0) {
            throw new IllegalArgumentException("Одиниця діаграми має бути додатною");
        }
        int count = (int) Math.ceil(Math.abs(amount) / unit);
        return "*".repeat(count);
    }

    private static String describe(Transaction t) {
        return t.getDescription() + " " + t.getAmount() + " (" + t.getDate() + ")";
    }
}
