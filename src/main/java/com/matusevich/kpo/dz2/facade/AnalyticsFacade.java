package com.matusevich.kpo.dz2.facade;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.Operation;
import com.matusevich.kpo.dz2.domain.OperationType;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Фасад для выполнения аналитических расчетов.
 */
public class AnalyticsFacade {

    // DTO для передачи результата
    public record AnalyticsReport(
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            BigDecimal netDifference
    ) {}

    private final OperationRepository operationRepository;

    @Inject
    public AnalyticsFacade(OperationRepository operationRepository) {
        this.operationRepository = operationRepository;
    }

    /**
     * Генерирует отчет о доходах и расходах за период.
     * @return DTO с результатами.
     */
    public AnalyticsReport generateIncomeExpenseReport(LocalDate start, LocalDate end) {
        List<Operation> ops = operationRepository.findByDateBetween(start, end);

        BigDecimal income = ops.stream()
                .filter(op -> op.getType() == OperationType.INCOME)
                .map(Operation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal expense = ops.stream()
                .filter(op -> op.getType() == OperationType.EXPENSE)
                .map(Operation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new AnalyticsReport(income, expense, income.subtract(expense));
    }
}