package com.matusevich.kpo.dz2.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Паттерн "Фабрика" для создания доменных объектов.
 * Гарантирует, что все объекты создаются в одном месте и проходят валидацию.
 */
public class DomainFactory {

    // Простые счетчики для генерации уникальных ID
    private long nextBankAccountId = 1;
    private long nextCategoryId = 1;
    private long nextOperationId = 1;

    /**
     * Создает новый банковский счет.
     *
     * @param name Название счета.
     * @return Созданный объект BankAccount.
     */
    public BankAccount createBankAccount(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя счета не может быть пустым.");
        }
        // Вызываем package-private конструктор
        return new BankAccount(nextBankAccountId++, name);
    }

    /**
     * Создает новую категорию.
     *
     * @param name Название категории.
     * @param type Тип (Доход/Расход).
     * @return Созданный объект Category.
     */
    public Category createCategory(String name, OperationType type) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя категории не может быть пустым.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Тип категории не может быть null.");
        }
        return new Category(nextCategoryId++, name, type);
    }

    /**
     * Создает новую финансовую операцию.
     * Проводит валидацию данных перед созданием.
     *
     * @param type          Тип (Доход/Расход).
     * @param bankAccountId ID счета.
     * @param categoryId    ID категории.
     * @param amount        Сумма.
     * @param date          Дата.
     * @param description   Описание.
     * @return Созданный объект Operation.
     */
    public Operation createOperation(OperationType type, long bankAccountId, long categoryId,
                                     BigDecimal amount, LocalDate date, String description) {
        if (type == null) {
            throw new IllegalArgumentException("Тип операции не может быть null.");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Сумма операции должна быть положительной.");
        }
        if (date == null) {
            throw new IllegalArgumentException("Дата операции не может быть null.");
        }
        // (Здесь также может быть проверка на существование bankAccountId и categoryId,
        // но эту логику мы позже передадим сервисному слою/фасаду)

        return new Operation(nextOperationId++, type, bankAccountId, categoryId, amount, date, description);
    }
}