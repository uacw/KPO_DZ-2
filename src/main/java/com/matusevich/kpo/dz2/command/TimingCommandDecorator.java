package com.matusevich.kpo.dz2.command;

/**
 * Паттерн "Декоратор": добавляет замер времени выполнения к любой команде.
 */
public class TimingCommandDecorator implements Command {

    private final Command wrappedCommand; // Команда, которую мы оборачиваем

    public TimingCommandDecorator(Command wrappedCommand) {
        this.wrappedCommand = wrappedCommand;
    }

    @Override
    public void execute() {
        long startTime = System.nanoTime(); // 1. Засекаем время

        try {
            wrappedCommand.execute(); // 2. Выполняем основную команду
        } finally {
            long endTime = System.nanoTime(); // 3. Засекаем время
            long durationMs = (endTime - startTime) / 1_000_000; // Переводим в миллисекунды

            // 4. Выводим результат
            System.out.println("[DEBUG] Сценарий '" + wrappedCommand.getClass().getSimpleName() +
                    "' выполнен за " + durationMs + " мс.");
        }
    }
}