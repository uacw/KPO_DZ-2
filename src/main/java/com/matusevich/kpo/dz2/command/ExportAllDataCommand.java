package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.exporter.Exporter;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;
import com.matusevich.kpo.dz2.ui.ConsoleHelper;

import java.util.Map;

public class ExportAllDataCommand implements Command {

    private final Map<String, Exporter> exporters;
    private final BankAccountRepository bankAccountRepo;
    private final CategoryRepository categoryRepo;
    private final OperationRepository operationRepo;

    @Inject
    public ExportAllDataCommand(Map<String, Exporter> exporters,
                                BankAccountRepository bankAccountRepo,
                                CategoryRepository categoryRepo,
                                OperationRepository operationRepo) {
        this.exporters = exporters;
        this.bankAccountRepo = bankAccountRepo;
        this.categoryRepo = categoryRepo;
        this.operationRepo = operationRepo;
    }

    @Override
    public void execute() {
        System.out.println("--- Экспорт всех данных ---");
        String format = ConsoleHelper.promptForString(
                "Введите формат (json, csv, yaml): ",
                s -> exporters.containsKey(s.toLowerCase()),
                "Ошибка: такой формат не поддерживается."
        );

        try {
            Exporter exporter = exporters.get(format.toLowerCase());

            // Экспортируем 3 файла
            exporter.export(bankAccountRepo.findAll(), "accounts." + format);
            exporter.export(categoryRepo.findAll(), "categories." + format);
            exporter.export(operationRepo.findAll(), "operations." + format);

            System.out.println("Данные (accounts, categories, operations) успешно экспортированы.");

        } catch (Exception e) {
            System.err.println("Ошибка экспорта: " + e.getMessage());
        }
    }
}