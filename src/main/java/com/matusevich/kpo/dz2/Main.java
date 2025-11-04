package com.matusevich.kpo.dz2;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.matusevich.kpo.dz2.command.*;
import com.matusevich.kpo.dz2.config.AppModule;
import com.matusevich.kpo.dz2.ui.Menu;

public class Main {
    public static void main(String[] args) {

        // 1. Создаем Инжектор. Guice читает AppModule и готовит все зависимости.
        Injector injector = Guice.createInjector(new AppModule());

        // 2. Создаем Меню. Включаем замер времени (true).
        Menu mainMenu = new Menu("HSE Bank - Учет финансов", true);

        // 3. Наполняем меню, ЗАПРАШИВАЯ команды у Guice.
        // Мы не используем 'new', мы просим 'injector.getInstance()'.
        // Guice сам создает команду и внедряет в нее все нужные фасады/репозитории.

        // --- Счета ---
        mainMenu.addAction("Создать банковский счет", injector.getInstance(CreateAccountCommand.class));
        mainMenu.addAction("Показать все банковские счета", injector.getInstance(ListAccountsCommand.class));

        // --- Категории ---
        mainMenu.addAction("Создать категорию", injector.getInstance(CreateCategoryCommand.class));
        mainMenu.addAction("Показать все категории", injector.getInstance(ListCategoriesCommand.class));

        // --- Операции ---
        mainMenu.addAction("Добавить операцию (доход/расход)", injector.getInstance(CreateOperationCommand.class));

        // --- Аналитика ---
        mainMenu.addAction("Отчет: Доходы/Расходы", injector.getInstance(RunAnalyticsReportCommand.class));

        // --- Импорт/Экспорт ---
        mainMenu.addAction("Импорт всех данных из файлов", injector.getInstance(ImportAllDataCommand.class));
        mainMenu.addAction("Экспорт всех данных в файлы", injector.getInstance(ExportAllDataCommand.class));

        // 4. Запускаем приложение
        System.out.println("Добро пожаловать в финансовый менеджер HSE Bank!");
        mainMenu.display();
        System.out.println("Работа завершена. До свидания!");
    }
}