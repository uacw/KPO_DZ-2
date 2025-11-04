package com.matusevich.kpo.dz2.domain;

import java.math.BigDecimal;

/**
 * Доменный класс "Банковский счет"
 */
public class BankAccount {

    private final long id;
    private String name;
    private BigDecimal balance;

    // Нужен для Jackson (библиотеки импорта/экспорта)
    BankAccount() {
        this.id = 0;
    }

    // Конструктор package-private,
    // чтобы его могла вызывать только наша Фабрика из того же пакета
    BankAccount(long id, String name) {
        this.id = id;
        this.name = name;
        this.balance = BigDecimal.ZERO; // Начальный баланс всегда 0
    }

    // Геттеры и сеттеры
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}