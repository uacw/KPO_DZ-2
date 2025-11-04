package com.matusevich.kpo.dz2.domain;


/**
 * Доменный класс "Категория" (доходов или расходов)
 */
public class Category {

    private final long id;
    private final OperationType type;
    private String name;

    // Нужен для Jackson
    Category() {
        this.id = 0;
        this.type = null;
    }

    Category(long id, String name, OperationType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    // Геттеры и сеттеры
    public long getId() {
        return id;
    }

    public OperationType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}