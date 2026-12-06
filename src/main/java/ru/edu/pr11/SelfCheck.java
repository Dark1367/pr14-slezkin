package ru.edu.pr11;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BooleanSupplier;

/**
 * 18 базовых проверок, проверки варианта 4 и прогон data/sample.csv без Maven.
 * @author Слезкин Илья Андреевич, ЭФБО-07-25
 */
public class SelfCheck {
    private static int passed, total;

    public static void main(String[] args) throws Exception {
        System.out.println("Базовые проверки (граница KPI по варианту: " + BonusCalculator.KPI_BOUNDARY + "):");
        check("record EmployeePerformance и accessor-методы", () -> {
            EmployeePerformance p = new EmployeePerformance(100000, 80, 4, 2);
            return p.salary() == 100000 && p.kpiPercent() == 80 && p.rating() == 4 && p.years() == 2;
        });
        bonus("типовой случай kpi=95, rating=4, years=2", 100000, 95, 4, 2, 15000);
        bonus("kpi=79.99 -> базовый 0.05", 100000, 79.99, 4, 2, 5000);
        bonus("kpi=80.00 -> по варианту теперь базовый 0.05", 100000, 80, 4, 2, 5000);
        bonus("rating=5 -> надбавка 0.05", 100000, 95, 5, 2, 20000);
        bonus("years=6 -> надбавка 0.02", 100000, 95, 4, 6, 17000);
        bonus("полный набор kpi=95, rating=5, years=6", 100000, 95, 5, 6, 22000);
        reject("salary=-1 (R2)", -1, 95, 4, 2);
        reject("kpi=-1 (R2)", 100000, -1, 4, 2);
        reject("rating=0", 100000, 95, 0, 2);
        reject("rating=6", 100000, 95, 6, 2);
        reject("years=-1 (R2)", 100000, 95, 4, -1);
        bonus("salary=0 -> премия 0", 0, 95, 4, 2, 0);
        check("независимость: порядок вызовов не влияет (R4)", () -> {
            BonusCalculator a = new BonusCalculator(), b = new BonusCalculator();
            double x1 = a.calculate(new EmployeePerformance(100000, 95, 5, 6));
            b.calculate(new EmployeePerformance(50000, 10, 1, 0));
            double x2 = a.calculate(new EmployeePerformance(100000, 95, 5, 6));
            return Math.abs(x1 - x2) < 1e-6;
        });
        check("один дефект = одна проверка: каждое поле отклоняется отдельно (R5)", () ->
                throwsIae(-1, 95, 4, 2) && throwsIae(1, -1, 4, 2) && throwsIae(1, 95, 0, 2) && throwsIae(1, 95, 4, -1));
        check("таблица границы KPI (аналог @CsvSource)", () -> {
            double[][] rows = {{89.99, 5000}, {90.0, 15000}, {90.01, 15000}, {0, 5000}};
            for (double[] r : rows) {
                if (Math.abs(new BonusCalculator().calculate(new EmployeePerformance(100000, r[0], 4, 2)) - r[1]) > 1e-6) return false;
            }
            return true;
        });
        check("некорректные значения бросают IllegalArgumentException (аналог assertThrows)", () ->
                throwsIae(-0.01, 95, 4, 2) && throwsIae(100000, 95, 4, -5));
        bonus("композиция коэффициентов: 0.05 + 0.05 + 0.02 (R1)", 100000, 70, 5, 6, 12000);

        System.out.println("Проверки варианта 4:");
        bonus("А: kpi=89.99 -> базовый коэффициент", 100000, 89.99, 4, 2, 5000);
        bonus("А: kpi=90.00 -> повышенный коэффициент (граница включена)", 100000, 90, 4, 2, 15000);
        check("Б: addKpiBoundary(90): ниже границы 0.05, на границе 0.15", () -> kpiBoundary(90));
        check("Б: граница не 80: при kpi=80 повышенного коэффициента нет", () -> !kpiBoundary(80));

        System.out.println((passed == total ? "PASS " : "FAIL ") + passed + "/" + total);
        Path sample = Path.of("data/sample.csv");
        if (Files.isRegularFile(sample)) {
            System.out.println("Data-driven: " + sample);
            BonusCsvRunner.run(sample, new BonusCalculator());
        }
    }

    /** Часть Б: 0.01 ниже границы базовый коэффициент, на границе повышенный. */
    private static boolean kpiBoundary(double boundary) {
        BonusCalculator c = new BonusCalculator();
        double below = c.calculate(new EmployeePerformance(100000, boundary - 0.01, 4, 2));
        double at = c.calculate(new EmployeePerformance(100000, boundary, 4, 2));
        return Math.abs(below - 5000) < 1e-6 && Math.abs(at - 15000) < 1e-6;
    }

    private static boolean throwsIae(double s, double k, int r, int y) {
        try {
            new BonusCalculator().calculate(new EmployeePerformance(s, k, r, y));
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void bonus(String title, double s, double k, int r, int y, double expected) {
        check(title + " = " + expected, () ->
                Math.abs(new BonusCalculator().calculate(new EmployeePerformance(s, k, r, y)) - expected) < 1e-6);
    }

    private static void reject(String title, double s, double k, int r, int y) {
        check(title + " -> IllegalArgumentException", () -> throwsIae(s, k, r, y));
    }

    private static void check(String title, BooleanSupplier test) {
        boolean ok;
        try {
            ok = test.getAsBoolean();
        } catch (RuntimeException e) {
            ok = false;
            title += " (исключение: " + e.getMessage() + ")";
        }
        total++;
        if (ok) passed++;
        System.out.printf("  [%s] %02d %s%n", ok ? "PASS" : "FAIL", total, title);
    }
}
