package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.facade.CategoryFacade;

public class ListCategoriesCommand implements Command {

    private final CategoryFacade categoryFacade;

    @Inject
    public ListCategoriesCommand(CategoryFacade categoryFacade) {
        this.categoryFacade = categoryFacade;
    }

    @Override
    public void execute() {
        System.out.println("--- Список всех категорий ---");
        var categories = categoryFacade.getAllCategories();

        if (categories.isEmpty()) {
            System.out.println("Категорий пока нет.");
            return;
        }

        for (var category : categories) {
            System.out.printf("ID: %d | Название: %s | Тип: %s\n",
                    category.getId(), category.getName(), category.getType());
        }
    }
}