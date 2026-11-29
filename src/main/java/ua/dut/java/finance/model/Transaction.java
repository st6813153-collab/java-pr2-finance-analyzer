package ua.dut.java.finance.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

/**
 * Модель банківської транзакції.
 * Гетери, сетери, equals/hashCode та конструктори генерує Lombok (@Data, @NoArgsConstructor, @AllArgsConstructor).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {
    /** Строгий формат дати: "31-02-2023" вважається помилкою, а не 28-02-2023. */
    public static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private String date;         // дата у форматі dd-MM-yyyy
    private double amount;       // сума: від'ємна — витрата, додатна — дохід
    private String description;  // опис (використовується як категорія)

    /** Дата транзакції як LocalDate. */
    public LocalDate toLocalDate() {
        return LocalDate.parse(date, DATE_FORMAT);
    }

    public boolean isExpense() {
        return amount < 0;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "date='" + date + '\'' +
                ", amount=" + amount +
                ", description='" + description + '\'' +
                '}';
    }
}
