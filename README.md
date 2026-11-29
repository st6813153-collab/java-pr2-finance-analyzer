# Практична робота 2. Фінансовий аналізатор

Програма для аналізу банківських транзакцій з CSV-файлу
[`pr2.csv`](https://informer.com.ua/dut/java/pr2.csv): загальний баланс, кількість транзакцій за місяць,
10 найбільших витрат, найбільша/найменша витрата за період, текстові діаграми витрат.

## Запуск
```bash
mvn compile exec:java   # аналіз (читає файл за URL, без мережі — локальну копію з resources)
mvn test                # модульні тести
```

## Структура
```
src/main/java/ua/dut/java/finance/
 ├─ Main.java
 ├─ model/Transaction.java                 — @Data @NoArgsConstructor @AllArgsConstructor (Lombok)
 ├─ io/
 │   ├─ DataSource.java                    — звідки читати рядки (Задача 1.2*)
 │   ├─ UrlDataSource.java, ClasspathDataSource.java
 │   ├─ TransactionParser.java             — як перетворити рядок на транзакцію
 │   └─ TransactionCSVReader.java          — abstract, static-методи
 ├─ analysis/TransactionAnalyzer.java      — abstract, static-методи
 └─ report/TransactionReportGenerator.java — abstract, static-методи
```

## Абстрактні класи зі статичними методами
`TransactionCSVReader`, `TransactionAnalyzer` і `TransactionReportGenerator` не зберігають стану,
тому переписані як `abstract`-класи зі `static`-методами. Створити їх екземпляр неможливо,
а в `Main` немає зайвих об'єктів:

```java
// було (за презентацією)
TransactionAnalyzer analyzer = new TransactionAnalyzer(transactions);
double balance = analyzer.calculateTotalBalance();

// стало
double balance = TransactionAnalyzer.calculateTotalBalance(transactions);
```

## Самостійна робота
- Тести читання CSV і визначення 10 найбільших витрат (а також решти методів) — `src/test`.
- `findLargestExpense` / `findSmallestExpense` — найбільша та найменша витрата за період.
- Текстові звіти по категоріях і по місяцях, де `*` = 1000 грн.
- Задача 1.2*: розділення джерела даних (`DataSource`) і обробки (`TransactionParser`).
