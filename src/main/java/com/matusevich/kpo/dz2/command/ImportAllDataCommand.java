package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.importer.AbstractDataImporter;
import com.matusevich.kpo.dz2.ui.ConsoleHelper;

import java.util.Map;

public class ImportAllDataCommand implements Command {

    private final Map<String, AbstractDataImporter> importers;

    @Inject
    public ImportAllDataCommand(Map<String, AbstractDataImporter> importers) {
        this.importers = importers;
    }

    @Override
    public void execute() {
        System.out.println("--- Полный импорт данных ---");
        System.out.println("ВНИМАНИЕ: Все текущие данные будут стерты.");
        String confirm = ConsoleHelper.promptForString(
                "Введите 'yes' для подтверждения: ",
                s -> true, ""
        );

        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Импорт отменен.");
            return;
        }

        String format = ConsoleHelper.promptForString(
                "Введите формат (json, csv, yaml): ",
                s -> importers.containsKey(s.toLowerCase()),
                "Ошибка: такой формат не поддерживается."
        );

        // --- ИСПРАВЛЕНИЕ: Запрашиваем пути к файлам ---
        String accPath = ConsoleHelper.promptForString(
                "Путь к файлу счетов (например, accounts." + format + "): ",
                s -> !s.isBlank(), "Путь не может быть пустым."
        );
        String catPath = ConsoleHelper.promptForString(
                "Путь к файлу категорий (например, categories." + format + "): ",
                s -> !s.isBlank(), "Путь не может быть пустым."
        );
        String opPath = ConsoleHelper.promptForString(
                "Путь к файлу операций (например, operations." + format + "): ",
                s -> !s.isBlank(), "Путь не может быть пустым."
        );

        AbstractDataImporter importer = importers.get(format.toLowerCase());

        // --- ИСПРАВЛЕНИЕ: Передаем пути, а не формат ---
        importer.importData(accPath, catPath, opPath);
    }
}