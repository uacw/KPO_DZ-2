package com.matusevich.kpo.dz2.repository;

import com.matusevich.kpo.dz2.domain.Operation;
import java.time.LocalDate;
import java.util.List;

public interface OperationRepository extends Repository<Operation, Long> {

    /**
     * Находит все операции, привязанные к конкретному счету.
     * @param accountId ID банковского счета.
     * @return Список операций.
     */
    List<Operation> findByBankAccountId(long accountId);

    /**
     * Находит все операции за указанный период.
     * @param start Начальная дата.
     * @param end Конечная дата.
     * @return Список операций.
     */
    List<Operation> findByDateBetween(LocalDate start, LocalDate end);
}