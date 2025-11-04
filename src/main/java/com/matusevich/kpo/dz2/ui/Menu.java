package com.matusevich.kpo.dz2.ui;

import com.matusevich.kpo.dz2.command.Command;
import com.matusevich.kpo.dz2.command.TimingCommandDecorator;

import java.util.ArrayList;
import java.util.List;

/**
 * Класс для создания и отображения интерактивного консольного меню.
 * Работает на основе паттерна "Команда".
 */
public class Menu {
    private record MenuItem(String description, Command command) {}

    private final List<MenuItem> items = new ArrayList<>();
    private final String title;
    private final boolean enableTiming;

    /**
     * @param title Заголовок меню
     * @param enableTiming Включить ли замер времени выполнения команд (Паттерн Декоратор)
     */
    public Menu(String title, boolean enableTiming) {
        this.title = title;
        this.enableTiming = enableTiming;
    }

    /**
     * Добавляет новый пункт меню.
     * @param description Текст пункта меню.
     * @param command Команда, которая выполнится при выборе.
     */
    public void addAction(String description, Command command) {
        Command finalCommand = command;

        // Паттерн "Декоратор": Оборачиваем команду, если включен замер времени
        if (enableTiming) {
            finalCommand = new TimingCommandDecorator(command);
        }

        items.add(new MenuItem(description, finalCommand));
    }

    /**
     * Отображает меню и запускает цикл обработки выбора пользователя.
     */
    public void display() {
        while (true) {
            System.out.println("\n--- " + title + " ---");
            for (int i = 0; i < items.size(); i++) {
                System.out.printf("%d. %s\n", i + 1, items.get(i).description());
            }
            System.out.println("0. Выход");

            // Используем наш ConsoleHelper
            int choice = ConsoleHelper.promptForInt(
                    "> Ваш выбор: ",
                    n -> n >= 0 && n <= items.size(),
                    "Ошибка: выберите пункт из списка."
            );

            if (choice == 0) {
                return; // Выход из меню
            }

            // Выполняем команду
            try {
                items.get(choice - 1).command().execute();
            } catch (Exception e) {
                System.err.println("Произошла непредвиденная ошибка: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}