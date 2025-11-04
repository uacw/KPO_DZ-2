package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.facade.AccountFacade;
import com.matusevich.kpo.dz2.ui.ConsoleHelper;

/**
 * Команда для создания нового банковского счета.
 */
public class CreateAccountCommand implements Command {

    private final AccountFacade accountFacade;

    @Inject
    public CreateAccountCommand(AccountFacade accountFacade) {
        this.accountFacade = accountFacade;
    }

    @Override
    public void execute() {
        System.out.println("--- Создание нового банковского счета ---");
        String name = ConsoleHelper.promptForString(
                "Введите название счета: ",
                s -> !s.isBlank(),
                "Название не может быть пустым."
        );

        try {
            var account = accountFacade.createAccount(name);
            System.out.println("Счет '" + account.getName() + "' успешно создан с ID " + account.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }
}