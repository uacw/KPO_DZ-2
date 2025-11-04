package com.matusevich.kpo.dz2.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Predicate;

/**
 * Вспомогательный класс для работы с консольным вводом.
 */
public class ConsoleHelper {
    // Создаем один Scanner на все приложение
    private static final Scanner scanner = new Scanner(System.in);

    /**
     * Запрашивает у пользователя ввод целого числа с валидацией.
     */
    public static int promptForInt(String prompt, Predicate<Integer> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine());
                if (validator.test(value)) {
                    return value;
                } else {
                    System.out.println(errorMessage);
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    /**
     * Запрашивает у пользователя ввод длинного целого числа (long) с валидацией.
     */
    public static long promptForLong(String prompt, Predicate<Long> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            try {
                long value = Long.parseLong(scanner.nextLine());
                if (validator.test(value)) {
                    return value;
                } else {
                    System.out.println(errorMessage);
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }

    /**
     * Запрашивает у пользователя ввод числа BigDecimal (для денег) с валидацией.
     */
    public static BigDecimal promptForBigDecimal(String prompt, Predicate<BigDecimal> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal value = new BigDecimal(scanner.nextLine());
                if (validator.test(value)) {
                    return value;
                } else {
                    System.out.println(errorMessage);
                }
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число (например, 150.75).");
            }
        }
    }

    /**
     * Запрашивает у пользователя ввод даты (LocalDate) с валидацией.
     * Принимает только формат yyyy-MM-dd.
     */
    public static LocalDate promptForDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                // Пытаемся распарсить дату. LocalDate.parse по умолчанию использует yyyy-MM-dd
                return LocalDate.parse(scanner.nextLine());
            } catch (DateTimeParseException e) {
                System.out.println("Ошибка: неверный формат даты. Ожидается формат 'yyyy-MM-dd'.");
            }
        }
    }

    /**
     * Запрашивает у пользователя ввод строки с валидацией.
     */
    public static String promptForString(String prompt, Predicate<String> validator, String errorMessage) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            if (validator.test(input)) {
                return input;
            } else {
                System.out.println(errorMessage);
            }
        }
    }
}