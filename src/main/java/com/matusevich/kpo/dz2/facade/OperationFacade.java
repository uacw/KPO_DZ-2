package com.matusevich.kpo.dz2.facade;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.Category;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.domain.Operation;
import com.matusevich.kpo.dz2.domain.OperationType;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Паттерн "Фасад" для управления Операциями.
 * Оркестрирует взаимодействие между фабрикой, репозиториями и другими фасадами.
 */
public class OperationFacade {

    private final DomainFactory factory;
    private final OperationRepository operationRepository;
    private final BankAccountRepository bankAccountRepository; // Нужен для валидации
    private final CategoryRepository categoryRepository;     // Нужен для валидации
    private final AccountFacade accountFacade;             // Нужен для обновления баланса

    @Inject
    public OperationFacade(DomainFactory factory,
                           OperationRepository operationRepository,
                           BankAccountRepository bankAccountRepository,
                           CategoryRepository categoryRepository,
                           AccountFacade accountFacade) {
        this.factory = factory;
        this.operationRepository = operationRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.categoryRepository = categoryRepository;
        this.accountFacade = accountFacade;
    }

    /**
     * Создает новую операцию, валидирует ее и обновляет баланс счета.
     * Это главный оркеструющий метод фасада.
     * @return true, если операция успешно создана, иначе false.
     */
    public boolean createOperation(long bankAccountId, long categoryId, BigDecimal amount,
                                   LocalDate date, String description) {

        // --- 1. Валидация ---
        // Проверяем, существует ли такой счет
        if (bankAccountRepository.findById(bankAccountId).isEmpty()) {
            System.out.println("Ошибка: Банковский счет с ID " + bankAccountId + " не найден.");
            return false;
        }

        // Проверяем, существует ли такая категория
        Optional<Category> categoryOpt = categoryRepository.findById(categoryId);
        if (categoryOpt.isEmpty()) {
            System.out.println("Ошибка: Категория с ID " + categoryId + " не найдена.");
            return false;
        }

        // --- 2. Обновление баланса ---
        Category category = categoryOpt.get();
        OperationType type = category.getType(); // Тип операции (Доход/Расход) определяется ее категорией

        // Конвертируем сумму для обновления баланса (доход - положительный, расход - отрицательный)
        BigDecimal amountForBalanceUpdate = (type == OperationType.INCOME) ? amount : amount.negate();

        // Пытаемся обновить баланс. accountFacade сам проверит, достаточно ли средств.
        boolean balanceUpdated = accountFacade.updateBalance(bankAccountId, amountForBalanceUpdate);

        if (!balanceUpdated) {
            // accountFacade уже вывел сообщение об ошибке (например, "Недостаточно средств")
            return false;
        }

        // --- 3. Создание и сохранение операции ---
        // (Фабрика проведет свою валидацию, например, что amount > 0)
        try {
            Operation operation = factory.createOperation(type, bankAccountId, categoryId, amount, date, description);
            operationRepository.save(operation);
            return true;
        } catch (IllegalArgumentException e) {
            // Если операция не создалась (например, из-за ошибки валидации в фабрике),
            // мы должны откатить изменение баланса.
            System.out.println("Ошибка создания операции: " + e.getMessage());
            // Откат: прибавляем списанную сумму или вычитаем добавленную
            // ВАЖНО: Для отката мы напрямую меняем баланс, минуя валидацию
            bankAccountRepository.findById(bankAccountId).ifPresent(account -> {
                BigDecimal rollbackAmount = amountForBalanceUpdate.negate();
                account.setBalance(account.getBalance().add(rollbackAmount));
                bankAccountRepository.save(account);
            });
            return false;
        }
    }

    /**
     * Возвращает список всех операций.
     */
    public List<Operation> getAllOperations() {
        return operationRepository.findAll();
    }

    /**
     * Возвращает список операций для конкретного счета.
     */
    public List<Operation> getOperationsForAccount(long accountId) {
        return operationRepository.findByBankAccountId(accountId);
    }

    /**
     * Возвращает список операций за период (для аналитики).
     */
    public List<Operation> getOperationsForPeriod(LocalDate start, LocalDate end) {
        return operationRepository.findByDateBetween(start, end);
    }
}