package com.matusevich.kpo.dz2.importer;

import com.matusevich.kpo.dz2.domain.BankAccount;
import com.matusevich.kpo.dz2.domain.Category;
import com.matusevich.kpo.dz2.domain.Operation;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.io.IOException; // <-- Добавь импорт
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public abstract class AbstractDataImporter {

    private final BankAccountRepository bankAccountRepo;
    private final CategoryRepository categoryRepo;
    private final OperationRepository operationRepo;

    public AbstractDataImporter(BankAccountRepository bankAccountRepo,
                                CategoryRepository categoryRepo,
                                OperationRepository operationRepo) {
        this.bankAccountRepo = bankAccountRepo;
        this.categoryRepo = categoryRepo;
        this.operationRepo = operationRepo;
    }

    /**
     * Шаблонный метод: определяет строгий порядок импорта.
     * --- ИСПРАВЛЕНИЕ: Принимает 3 пути к файлам ---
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
        }
    }

    // --- ИСПРАВЛЕНИЕ: Добавлена проверка на существование файла ---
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
    }

    // --- Абстрактный шаг ---
    protected abstract <T> List<T> parse(String content, Class<T> type) throws Exception;
}