package ua.dut.java.finance.analysis;

import ua.dut.java.finance.model.Transaction;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Аналіз списку транзакцій.
 *
 * <p>Абстрактний клас зі статичними методами: аналізатор не зберігає список у полі,
 * а отримує його параметром, тому для кожного аналізу не потрібно створювати новий об'єкт.</p>
 */
public abstract class TransactionAnalyzer {
    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("MM-yyyy");
    public static final int DEFAULT_TOP = 10;

    /** Задача 2. Загальний баланс усіх транзакцій. */
    public static double calculateTotalBalance(List<Transaction> transactions) {
        double balance = 0;
        for (Transaction transaction : transactions) {
            balance += transaction.getAmount();
        }
        return balance;
    }

    /** Задача 3. Кількість транзакцій за місяць у форматі "MM-yyyy". */
    public static int countTransactionsByMonth(List<Transaction> transactions, String monthYear) {
        int count = 0;
        for (Transaction transaction : transactions) {
            String transactionMonthYear = transaction.toLocalDate().format(MONTH_FORMAT);
            if (transactionMonthYear.equals(monthYear)) {
                count++;
            }
        }
        return count;
    }

    /** Задача 5. 10 найбільших витрат. */
    public static List<Transaction> findTopExpenses(List<Transaction> transactions) {
        return findTopExpenses(transactions, DEFAULT_TOP);
    }

    /** N найбільших витрат (від'ємні суми, від найбільшої за модулем). */
    public static List<Transaction> findTopExpenses(List<Transaction> transactions, int limit) {
        return transactions.stream()
                .filter(Transaction::isExpense)                        // лише витрати
                .sorted(Comparator.comparing(Transaction::getAmount))  // -9100 < -8800 < ...
                .limit(limit)
                .collect(Collectors.toList());
    }

    /** Самостійна. Найбільша витрата (за модулем) за період [from; to] включно. */
    public static Optional<Transaction> findLargestExpense(List<Transaction> transactions,
                                                           LocalDate from, LocalDate to) {
        return expensesInPeriod(transactions, from, to).stream()
                .min(Comparator.comparing(Transaction::getAmount));
    }

    /** Самостійна. Найменша витрата (за модулем) за період [from; to] включно. */
    public static Optional<Transaction> findSmallestExpense(List<Transaction> transactions,
                                                            LocalDate from, LocalDate to) {
        return expensesInPeriod(transactions, from, to).stream()
                .max(Comparator.comparing(Transaction::getAmount));
    }

    /** Самостійна. Сумарні витрати по категоріях (додатні числа), від найбільшої. */
    public static Map<String, Double> expensesByCategory(List<Transaction> transactions) {
        return transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(Transaction::getDescription,
                        Collectors.summingDouble(t -> -t.getAmount())))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue,
                        (a, b) -> a, LinkedHashMap::new));
    }

    /** Самостійна. Сумарні витрати по місяцях (ключ "MM-yyyy"), у хронологічному порядку. */
    public static Map<String, Double> expensesByMonth(List<Transaction> transactions) {
        Map<YearMonth, Double> byMonth = transactions.stream()
                .filter(Transaction::isExpense)
                .collect(Collectors.groupingBy(t -> YearMonth.from(t.toLocalDate()),
                        TreeMap::new, Collectors.summingDouble(t -> -t.getAmount())));
        Map<String, Double> result = new LinkedHashMap<>();
        byMonth.forEach((ym, sum) -> result.put(ym.format(MONTH_FORMAT), sum));
        return result;
    }

    private static List<Transaction> expensesInPeriod(List<Transaction> transactions,
                                                      LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("Початок періоду пізніше за кінець: " + from + " > " + to);
        }
        return transactions.stream()
                .filter(Transaction::isExpense)
                .filter(t -> {
                    LocalDate d = t.toLocalDate();
                    return !d.isBefore(from) && !d.isAfter(to);
                })
                .toList();
    }
}
