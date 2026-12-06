package ru.edu.pr11;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Чтение CSV salary;kpi;rating;years[;expected] и расчёт премии.
 * Запуск: java -cp out ru.edu.pr11.BonusCsvRunner [файл]
 * Без аргумента путь читается из System.in.
 * @author Слезкин Илья Андреевич, ЭФБО-07-25
 */
public class BonusCsvRunner {
    private static final double EPS = 0.01;

    public static void main(String[] args) throws IOException {
        String path;
        if (args.length > 0) {
            path = args[0];
        } else {
            System.out.print("Введите путь к CSV-файлу: ");
            Scanner scanner = new Scanner(System.in);
            path = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
        }
        Path file;
        try {
            file = Path.of(path.isEmpty() ? "data/sample.csv" : path);
        } catch (InvalidPathException e) {
            System.out.println("Некорректный путь: " + path);
            return;
        }
        if (!Files.isRegularFile(file)) {
            System.out.println("Файл не найден: " + file);
            return;
        }
        run(file, new BonusCalculator());
    }

    /** Возвращает число строк, где результат не совпал с expected. */
    public static int run(Path file, BonusCalculator calc) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        int ok = 0, fail = 0, mismatch = 0;
        for (int i = 1; i < lines.size(); i++) {
            String line = stripComment(lines.get(i));
            if (line.isEmpty()) continue;
            String[] p = line.split(";", -1);
            String expected = p.length == 5 ? p[4].trim() : "";
            String result;
            try {
                if (p.length != 4 && p.length != 5) {
                    throw new IllegalArgumentException("format: expected 4 or 5 fields, got " + p.length);
                }
                EmployeePerformance e = new EmployeePerformance(
                        number(p[0], "salary"), number(p[1], "kpi"), integer(p[2], "rating"), integer(p[3], "years"));
                double bonus = calc.calculate(e);
                result = String.format(java.util.Locale.ROOT, "%.2f", bonus);
                ok++;
            } catch (IllegalArgumentException ex) {
                result = "FAIL " + ex.getMessage();
                fail++;
            }
            boolean same = expected.isEmpty() || matches(expected, result);
            if (!same) mismatch++;
            String mark = expected.isEmpty() ? "" : (same ? "  [совпало]" : "  [ОЖИДАЛОСЬ " + expected + "]");
            System.out.println("  строка " + (i + 1) + ": " + line + " -> " + result + mark);
        }
        System.out.println("Итого: рассчитано " + ok + ", отклонено " + fail + ", расхождений с expected: " + mismatch);
        return mismatch;
    }

    private static boolean matches(String expected, String result) {
        if (expected.equalsIgnoreCase("FAIL")) return result.startsWith("FAIL");
        if (result.startsWith("FAIL")) return false;
        return Math.abs(Double.parseDouble(expected) - Double.parseDouble(result)) < EPS;
    }

    private static double number(String text, String field) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("format: " + field + " is not a number: '" + text.trim() + "'");
        }
    }

    private static int integer(String text, String field) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("format: " + field + " is not an integer: '" + text.trim() + "'");
        }
    }

    private static String stripComment(String line) {
        int hash = line.indexOf('#');
        return (hash >= 0 ? line.substring(0, hash) : line).trim();
    }
}
