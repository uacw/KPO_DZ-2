package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.facade.AccountFacade;
import java.math.BigDecimal;

/**
 * Команда для вывода списка всех банковских счетов.
 */
public class ListAccountsCommand implements Command {

    private final AccountFacade accountFacade;

    @Inject
    public ListAccountsCommand(AccountFacade accountFacade) {
        this.accountFacade = accountFacade;
    }

    @Override
    public void execute() {
        System.out.println("--- Список банковских счетов ---");
        var accounts = accountFacade.getAllAccounts();

        if (accounts.isEmpty()) {
            System.out.println("Счетов пока нет.");
            return;
        }

        for (var account : accounts) {
            // Форматируем баланс для красивого вывода
            String balanceStr = String.format("%,.2f", account.getBalance().setScale(2, BigDecimal.ROUND_HALF_UP));
            System.out.printf("ID: %d | Название: %s | Баланс: %s руб.\n",
                    account.getId(), account.getName(), balanceStr);
        }
    }
}