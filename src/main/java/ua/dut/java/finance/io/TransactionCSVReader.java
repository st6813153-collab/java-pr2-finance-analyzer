package ua.dut.java.finance.io;

import ua.dut.java.finance.model.Transaction;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

/**
 * Читання транзакцій з CSV.
 *
 * <p>Клас абстрактний і має лише статичні методи: він не зберігає стану, тому створювати
 * його екземпляри немає сенсу. Модифікатор {@code abstract} забороняє {@code new TransactionCSVReader()},
 * а виклики виглядають як {@code TransactionCSVReader.readTransactions(...)}.</p>
 */
public abstract class TransactionCSVReader {

    /** Читання з довільного джерела довільним парсером. */
    public static List<Transaction> readTransactions(DataSource source, TransactionParser parser) {
        try {
            return source.readLines().stream()
                    .map(parser::parse)
                    .flatMap(Optional::stream)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Не вдалося прочитати дані з джерела: " + source, e);
        }
    }

    /** Читання CSV з довільного джерела. */
    public static List<Transaction> readTransactions(DataSource source) {
        return readTransactions(source, TransactionParser.csv());
    }

    /** Читання CSV за URL (як у презентації). */
    public static List<Transaction> readTransactions(String url) {
        return readTransactions(new UrlDataSource(url));
    }
}
