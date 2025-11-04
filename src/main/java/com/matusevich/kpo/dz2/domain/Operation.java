package com.matusevich.kpo.dz2.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Доменный класс "Операция" (доход или расход)
 */
public class Operation {

    private final long id;
    private final OperationType type;
    private final long bankAccountId;
    private final long categoryId;
    private final BigDecimal amount;
    private final LocalDate date;

    private String description;

    // Нужен для Jackson
    Operation() {
        this.id = 0;
        this.type = null;
        this.bankAccountId = 0;
        this.categoryId = 0;
        this.amount = null;
        this.date = null;
    }

    Operation(long id, OperationType type, long bankAccountId, long categoryId,
              BigDecimal amount, LocalDate date, String description) {
        this.id = id;
        this.type = type;
        this.bankAccountId = bankAccountId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    // Геттеры (сеттеры не для всех полей, т.к. операция не должна сильно меняться)
    public long getId() { return id; }
    public OperationType getType() { return type; }
    public long getBankAccountId() { return bankAccountId; }
    public long getCategoryId() { return categoryId; }
    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}