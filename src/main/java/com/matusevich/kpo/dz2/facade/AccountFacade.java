package com.matusevich.kpo.dz2.facade;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.BankAccount;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Паттерн "Фасад" для управления банковскими счетами.
 * Скрывает сложность взаимодействия между фабрикой и репозиторием.
 */
public class AccountFacade {

    private final DomainFactory factory;
    private final BankAccountRepository repository;

    // Внедряем все зависимости через Guice.
    @Inject
    public AccountFacade(DomainFactory factory, BankAccountRepository repository) {
        this.factory = factory;
        this.repository = repository;
    }

    /**
     * Создает новый банковский счет и сразу сохраняет его.
     * @param name Название счета.
     * @return Созданный BankAccount.
     */
    public BankAccount createAccount(String name) {
        BankAccount account = factory.createBankAccount(name);
        repository.save(account);
        return account;
    }

    /**
     * Возвращает список всех счетов.
     * @return List<BankAccount>
     */
    public List<BankAccount> getAllAccounts() {
        return repository.findAll();
    }

    /**
     * Находит счет по ID.
     * @param id ID счета.
     * @return Optional<BankAccount>
     */
    public Optional<BankAccount> getAccountById(long id) {
        return repository.findById(id);
    }

    /**
     * Обновляет баланс счета.
     * Это бизнес-логика, и ее место - в Фасаде.
     * @param accountId ID счета.
     * @param amount Сумма для добавления (может быть отрицательной для списания).
     */
    public boolean updateBalance(long accountId, BigDecimal amount) {
        Optional<BankAccount> accountOpt = repository.findById(accountId);
        if (accountOpt.isEmpty()) {
            // Счета не существует
            return false;
        }

        BankAccount account = accountOpt.get();
        BigDecimal newBalance = account.getBalance().add(amount);

        // Бизнес-правило: баланс не может стать отрицательным
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Ошибка: Недостаточно средств на счете '" + account.getName() + "'.");
            return false;
        }

        account.setBalance(newBalance);
        repository.save(account); // Сохраняем обновленный объект
        return true;
    }
}