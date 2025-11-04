package com.matusevich.kpo.dz2.importer;

import com.matusevich.kpo.dz2.domain.BankAccount;
import com.matusevich.kpo.dz2.domain.Category;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.domain.Operation;
import com.matusevich.kpo.dz2.domain.OperationType;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class AbstractDataImporter {

    private final BankAccountRepository bankAccountRepo;
    private final CategoryRepository categoryRepo;
    private final OperationRepository operationRepo;
    private final DomainFactory domainFactory; // Добавили для обновления счетчиков

    public AbstractDataImporter(BankAccountRepository bankAccountRepo,
                                CategoryRepository categoryRepo,
                                OperationRepository operationRepo,
                                DomainFactory domainFactory) {
        this.bankAccountRepo = bankAccountRepo;
        this.categoryRepo = categoryRepo;
        this.operationRepo = operationRepo;
        this.domainFactory = domainFactory;
    }

    /**
     * Шаблонный метод: определяет строгий порядок импорта.
     */
    public final void importData(String accountsPath, String categoriesPath, String operationsPath) {
        try {
            System.out.println("Начат полный импорт данных...");

            // --- 1. Счета ---
            String accContent = readContent(accountsPath);
            List<BankAccount> accounts = parse(accContent, BankAccount.class);

            // --- 2. Категории ---
            String catContent = readContent(categoriesPath);
            List<Category> categories = parse(catContent, Category.class);

            // --- 3. Операции ---
            String opContent = readContent(operationsPath);
            List<Operation> operations = parse(opContent, Operation.class);

            // --- 4. Сохранение (в строгом порядке) ---
            saveAll(accounts, categories, operations);

            System.out.println("Импорт успешно завершен.");

        } catch (Exception e) {
            System.err.println("Критическая ошибка импорта: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String readContent(String fileName) throws Exception {
        Path path = Path.of(fileName);
        if (!Files.exists(path)) {
            throw new IOException("Файл не найден: " + fileName);
        }
        System.out.println("Чтение файла: " + fileName);
        return Files.readString(path);
    }

    private void saveAll(List<BankAccount> accounts, List<Category> categories, List<Operation> operations) {
        // Очищаем старые данные (т.к. у нас in-memory)
        bankAccountRepo.deleteAll();
        categoryRepo.deleteAll();
        operationRepo.deleteAll();

        // Загружаем новые в правильном порядке
        accounts.forEach(bankAccountRepo::save);
        categories.forEach(categoryRepo::save);
        operations.forEach(operationRepo::save);

        System.out.printf("Загружено: %d счетов, %d категорий, %d операций.\n",
                accounts.size(), categories.size(), operations.size());

        // --- ИСПРАВЛЕНИЕ БАГ #6: Пересчет балансов ---
        recalculateBalances(operations);

        // --- ИСПРАВЛЕНИЕ БАГ #5: Обновление счетчиков ID ---
        resetFactoryCounters(accounts, categories, operations);
    }

    /**
     * Пересчитывает балансы счетов на основе импортированных операций.
     * ВАЖНО: Это обнуляет текущие балансы и пересчитывает их заново.
     */
    private void recalculateBalances(List<Operation> operations) {
        System.out.println("Пересчет балансов счетов...");

        // Группируем операции по счетам
        Map<Long, List<Operation>> operationsByAccount = operations.stream()
                .collect(Collectors.groupingBy(Operation::getBankAccountId));

        // Для каждого счета пересчитываем баланс
        operationsByAccount.forEach((accountId, ops) -> {
            bankAccountRepo.findById(accountId).ifPresent(account -> {
                BigDecimal balance = BigDecimal.ZERO;

                // Суммируем все операции
                for (Operation op : ops) {
                    if (op.getType() == OperationType.INCOME) {
                        balance = balance.add(op.getAmount());
                    } else { // EXPENSE
                        balance = balance.subtract(op.getAmount());
                    }
                }

                // Обновляем баланс
                account.setBalance(balance);
                bankAccountRepo.save(account);
            });
        });

        System.out.println("Балансы пересчитаны.");
    }

    /**
     * Обновляет счетчики ID в фабрике на основе максимальных ID из импортированных данных.
     */
    private void resetFactoryCounters(List<BankAccount> accounts, List<Category> categories, List<Operation> operations) {
        long maxAccountId = accounts.stream().mapToLong(BankAccount::getId).max().orElse(0);
        long maxCategoryId = categories.stream().mapToLong(Category::getId).max().orElse(0);
        long maxOperationId = operations.stream().mapToLong(Operation::getId).max().orElse(0);

        domainFactory.resetCounters(maxAccountId, maxCategoryId, maxOperationId);
        System.out.println("Счетчики ID обновлены.");
    }

    // --- Абстрактный шаг ---
    protected abstract <T> List<T> parse(String content, Class<T> type) throws Exception;
}