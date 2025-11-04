package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.facade.OperationFacade;
import com.matusevich.kpo.dz2.ui.ConsoleHelper;

import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateOperationCommand implements Command {

    private final OperationFacade operationFacade;

    @Inject
    public CreateOperationCommand(OperationFacade operationFacade) {
        this.operationFacade = operationFacade;
    }

    @Override
    public void execute() {
        System.out.println("--- Создание новой операции ---");
        try {
            long accountId = ConsoleHelper.promptForLong(
                    "ID счета: ",
                    id -> id > 0, // Предикат-валидатор
                    "ID счета должен быть положительным числом." // Сообщение об ошибке
            );

            long categoryId = ConsoleHelper.promptForLong(
                    "ID категории: ",
                    id -> id > 0, // Предикат-валидатор
                    "ID категории должен быть положительным числом." // Сообщение об ошибке
            );

            BigDecimal amount = ConsoleHelper.promptForBigDecimal(
                    "Сумма: ",
                    val -> val.compareTo(BigDecimal.ZERO) > 0,
                    "Сумма должна быть положительной."
            );

            LocalDate date = ConsoleHelper.promptForDate("Дата (yyyy-MM-dd): ");
            String desc = ConsoleHelper.promptForString("Описание (оставьте пустым, если не нужно): ", s -> true, "");

            boolean success = operationFacade.createOperation(accountId, categoryId, amount, date, desc);

            if (success) {
                System.out.println("Операция успешно создана.");
            } else {
                // Фасад уже вывел причину (например, "Недостаточно средств")
                System.out.println("Не удалось создать операцию.");
            }

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
}