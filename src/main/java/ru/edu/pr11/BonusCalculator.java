package ru.edu.pr11;

/**
 * Расчёт премии. Дефекты стартовой версии исправлены точечно.
 * @author Слезкин Илья Андреевич, ЭФБО-07-25
 */
public class BonusCalculator {
    /** Вариант 4, часть А: повышенный коэффициент при KPI от 90 (было 80). */
    public static final double KPI_BOUNDARY = 90.0;

    public double calculate(EmployeePerformance p) {
        // Дефект 1: было return 0, теперь отклонение (R2).
        if (p.salary() < 0) throw new IllegalArgumentException("salary must be >= 0");
        // Для kpi < 0 проверки не было.
        if (p.kpiPercent() < 0) throw new IllegalArgumentException("kpiPercent must be >= 0");
        // Дефект 3: rating проверяется на диапазон 1..5.
        if (p.rating() < 1 || p.rating() > 5) throw new IllegalArgumentException("rating must be 1..5");
        // Дефект 4: years < 0 отклоняется.
        if (p.years() < 0) throw new IllegalArgumentException("years must be >= 0");
        // Дефект 2: было > 80, граница теперь включается (R3).
        double rate = p.kpiPercent() >= KPI_BOUNDARY ? 0.15 : 0.05;
        if (p.rating() == 5) rate += 0.05;
        if (p.years() > 5) rate += 0.02;
        return p.salary() * rate;
    }
}
