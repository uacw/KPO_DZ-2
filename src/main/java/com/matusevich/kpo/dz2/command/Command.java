package com.matusevich.kpo.dz2.command;

/**
 * Паттерн "Команда": интерфейс для всех пользовательских сценариев.
 */
public interface Command {
    /**
     * Выполнить команду.
     */
    void execute();
}