# Практическая работа № 14. Автоматические тесты, Maven и проверка граничных условий

Автор: Слезкин Илья Андреевич, ЭФБО-07-25. Вариант 4.

Сервис расчёта премии `BonusCalculator` (пакет `ru.edu.pr11`): дефекты стартовой версии
найдены тестами и исправлены точечно. Вариант 4: граница KPI 90 вместо 80,
проверочный метод `addKpiBoundaryTest(double boundary)`.

## Структура

- `pom.xml` : Maven, JUnit 5
- `src/main/java/ru/edu/pr11/` : EmployeePerformance, BonusCalculator, BonusCsvRunner, SelfCheck
- `src/test/java/ru/edu/pr11/` : BonusCalculatorTest (16 тестовых методов)
- `data/sample.csv` : входные данные `salary;kpi;rating;years;expected`
- `diagrams/` : Activity-диаграмма и диаграмма классов (.dot и .png)
- `DECISIONS.md`, `REPORT.docx`

## Запуск тестов

```bash
mvn test
```

## Без Maven

```bash
./run_selfcheck.sh        # или run_selfcheck.bat
```

SelfCheck выполняет 18 базовых проверок, 4 проверки варианта и прогон `data/sample.csv`.

Интерактивный режим (путь к CSV вводится с клавиатуры):

```bash
java -cp out ru.edu.pr11.BonusCsvRunner
```

## Отчёт

[REPORT.docx](REPORT.docx)
