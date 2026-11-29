package ua.dut.java.finance.io;

import java.io.IOException;
import java.util.List;

/**
 * Джерело даних (Задача 1.2*): відповідає лише за те, ЗВІДКИ читати рядки.
 * Як ці рядки перетворюються на транзакції, вирішує {@link TransactionParser}.
 * Так можна додати нове джерело (файл, URL, БД) без зміни логіки обробки.
 */
@FunctionalInterface
public interface DataSource {
    List<String> readLines() throws IOException;
}
