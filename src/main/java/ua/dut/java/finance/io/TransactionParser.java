package ua.dut.java.finance.io;

import ua.dut.java.finance.model.Transaction;

import java.util.Optional;

/**
 * Перетворення одного рядка даних у транзакцію (Задача 1.2*).
 * Для іншого формату (JSON, XML, інший роздільник) достатньо нової реалізації.
 */
@FunctionalInterface
public interface TransactionParser {

    /** @return транзакція або порожній Optional, якщо рядок треба пропустити */
    Optional<Transaction> parse(String line);

    /** Парсер CSV-формату "dd-MM-yyyy,сума,опис". */
    static TransactionParser csv() {
        return line -> {
            if (line == null) {
                return Optional.empty();
            }
            String clean = line.replace("﻿", "").trim(); // BOM на початку файлу
            if (clean.isEmpty()) {
                return Optional.empty();
            }
            String[] values = clean.split(",", 3);
            if (values.length < 3) {
                System.err.println("Пропущено некоректний рядок: " + line);
                return Optional.empty();
            }
            try {
                Transaction t = new Transaction(values[0].trim(),
                        Double.parseDouble(values[1].trim()), values[2].trim());
                t.toLocalDate(); // перевірка формату дати
                return Optional.of(t);
            } catch (RuntimeException e) {
                System.err.println("Пропущено некоректний рядок: " + line);
                return Optional.empty();
            }
        };
    }
}
