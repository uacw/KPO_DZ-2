package com.matusevich.kpo.dz2.command;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.facade.AnalyticsFacade;
import com.matusevich.kpo.dz2.ui.ConsoleHelper;

import java.time.LocalDate;

public class RunAnalyticsReportCommand implements Command {

    private final AnalyticsFacade analyticsFacade;

    @Inject
    public RunAnalyticsReportCommand(AnalyticsFacade analyticsFacade) {
        this.analyticsFacade = analyticsFacade;
    }

    @Override
    public void execute() {
        System.out.println("--- Отчет: Доходы/Расходы ---");
        try {
            LocalDate start = ConsoleHelper.promptForDate("Введите начальную дату (yyyy-MM-dd): ");
            LocalDate end = ConsoleHelper.promptForDate("Введите конечную дату (yyyy-MM-dd): ");

            if (start.isAfter(end)) {
                System.out.println("Ошибка: Начальная дата не может быть позже конечной.");
                return;
            }

            AnalyticsFacade.AnalyticsReport report = analyticsFacade.generateIncomeExpenseReport(start, end);

            System.out.println("--- Результаты за период с " + start + " по " + end + " ---");
            System.out.printf("Всего доходов: %,.2f руб.\n", report.totalIncome());
            System.out.printf("Всего расходов: %,.2f руб.\n", report.totalExpense());
            System.out.printf("Чистая разница: %,.2f руб.\n", report.netDifference());

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        }
    }
}