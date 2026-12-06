package ru.edu.pr11;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты как спецификация правил R1-R5 и варианта 4.
 * Каждый тест создаёт свои объекты (R4), один дефект = один тест (R5).
 * @author Слезкин Илья Андреевич, ЭФБО-07-25
 */
class BonusCalculatorTest {
    private static final double SALARY = 100000;
    private static final double EPS = 1e-6;

    private static double bonus(double salary, double kpi, int rating, int years) {
        return new BonusCalculator().calculate(new EmployeePerformance(salary, kpi, rating, years));
    }

    // R2, дефект 1: отрицательная зарплата возвращала 0.
    @Test
    void negativeSalaryMustBeRejected() {
        BonusCalculator calc = new BonusCalculator();
        EmployeePerformance p = new EmployeePerformance(-1, 95, 4, 2);
        assertThrows(IllegalArgumentException.class, () -> calc.calculate(p));
    }

    // R3 по варианту 4: 79.99 и 80.00 теперь оба ниже границы 90.
    @Test
    void boundaryAtEightyPercent() {
        assertEquals(5000, bonus(SALARY, 79.99, 4, 2), EPS);
        assertEquals(5000, bonus(SALARY, 80.00, 4, 2), EPS);
    }

    // R3, дефект 2: строгое > теряло значение на границе.
    @Test
    void boundaryAtNinetyPercent() {
        assertEquals(5000, bonus(SALARY, 89.99, 4, 2), EPS);
        assertEquals(15000, bonus(SALARY, 90.00, 4, 2), EPS);
    }

    // R2: отрицательный KPI.
    @Test
    void negativeKpiMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, -1, 4, 2));
    }

    // Дефект 3: rating ниже диапазона.
    @Test
    void ratingZeroMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, 95, 0, 2));
    }

    // Дефект 3: rating выше диапазона.
    @Test
    void ratingSixMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, 95, 6, 2));
    }

    // R2, дефект 4: отрицательный стаж.
    @Test
    void negativeYearsMustBeRejected() {
        assertThrows(IllegalArgumentException.class, () -> bonus(SALARY, 95, 4, -1));
    }

    // Граница: salary = 0 допустима.
    @Test
    void zeroSalaryGivesZeroBonus() {
        assertDoesNotThrow(() -> bonus(0, 95, 4, 2));
        assertEquals(0.0, bonus(0, 95, 4, 2), EPS);
    }

    // Граница: rating = 1 допустим, надбавки нет.
    @Test
    void ratingOneIsValid() {
        assertEquals(15000, bonus(SALARY, 95, 1, 2), EPS);
    }

    @Test
    void ratingFiveAddsBonus() {
        assertEquals(20000, bonus(SALARY, 95, 5, 2), EPS);
    }

    // Граница стажа: 5 без надбавки.
    @Test
    void yearsFiveHasNoSeniorBonus() {
        assertEquals(15000, bonus(SALARY, 95, 4, 5), EPS);
    }

    // Граница стажа: 6 с надбавкой 0.02.
    @Test
    void yearsSixAddsSeniorBonus() {
        assertEquals(17000, bonus(SALARY, 95, 4, 6), EPS);
    }

    // R1: базовый + рейтинг + стаж.
    @Test
    void rateCompositionTest() {
        assertEquals(22000, bonus(SALARY, 95, 5, 6), EPS);
        assertEquals(12000, bonus(SALARY, 70, 5, 6), EPS);
    }

    // R4: результат не зависит от предыдущих вызовов.
    @Test
    void testOrderIndependenceTest() {
        BonusCalculator calc = new BonusCalculator();
        double first = calc.calculate(new EmployeePerformance(SALARY, 95, 5, 6));
        calc.calculate(new EmployeePerformance(50000, 10, 1, 0));
        assertEquals(first, calc.calculate(new EmployeePerformance(SALARY, 95, 5, 6)), EPS);
    }

    // Параметризованная граница KPI: каждая строка отдельный случай.
    @ParameterizedTest
    @CsvSource({"0, 5000", "79.99, 5000", "80.00, 5000", "89.99, 5000", "90.00, 15000", "90.01, 15000", "100, 15000"})
    void kpiBoundaryTable(double kpi, double expected) {
        assertEquals(expected, bonus(SALARY, kpi, 4, 2), EPS);
    }

    // Вариант 4, часть Б: проверка границы KPI для заданного значения.
    @ParameterizedTest
    @ValueSource(doubles = {BonusCalculator.KPI_BOUNDARY})
    void addKpiBoundaryTest(double boundary) {
        assertEquals(5000, bonus(SALARY, boundary - 0.01, 4, 2), EPS, "ниже границы базовый 0.05");
        assertEquals(15000, bonus(SALARY, boundary, 4, 2), EPS, "на границе повышенный 0.15");
    }
}
