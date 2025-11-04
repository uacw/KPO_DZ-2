package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.OperationType;
import com.matusevich.kpo.dz2.facade.CategoryFacade;
import com.matusevich.kpo.dz2.ui.ConsoleHelper;

public class CreateCategoryCommand implements Command {

    private final CategoryFacade categoryFacade;

    @Inject
    public CreateCategoryCommand(CategoryFacade categoryFacade) {
        this.categoryFacade = categoryFacade;
    }

    @Override
    public void execute() {
        System.out.println("--- Создание новой категории ---");
        try {
            String name = ConsoleHelper.promptForString(
                    "Введите название категории: ",
                    s -> !s.isBlank(),
                    "Название не может быть пустым."
            );

            String typeStr = ConsoleHelper.promptForString(
                    "Введите тип (income/expense): ",
                    s -> s.equalsIgnoreCase("income") || s.equalsIgnoreCase("expense"),
                    "Ошибка: введите 'income' или 'expense'."
            );

            OperationType type = typeStr.equalsIgnoreCase("income") ? OperationType.INCOME : OperationType.EXPENSE;

            var category = categoryFacade.createCategory(name, type);
            System.out.println("Категория '" + category.getName() + "' (ID: " + category.getId() + ") успешно создана.");

        } catch (IllegalArgumentException e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
}