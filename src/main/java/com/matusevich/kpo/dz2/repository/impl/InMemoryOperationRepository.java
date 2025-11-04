package com.matusevich.kpo.dz2.repository.impl;

import com.matusevich.kpo.dz2.domain.Operation;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Реализация репозитория операций в памяти.
 * Потокобезопасна: использует ConcurrentHashMap.
 */
public class InMemoryOperationRepository implements OperationRepository {

    // In-memory хранилище
    private final Map<Long, Operation> storage = new ConcurrentHashMap<>();

    @Override
    public Optional<Operation> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Operation> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void save(Operation entity) {
        // Атомарное создание или обновление
        storage.put(entity.getId(), entity);
    }

    @Override
    public void delete(Long id) {
        storage.remove(id);
    }

    /**
     * Находит все операции по ID счета.
     * Использует Stream API для фильтрации.
     */
    @Override
    public List<Operation> findByBankAccountId(long accountId) {
        return storage.values().stream()
                .filter(operation -> operation.getBankAccountId() == accountId)
                .collect(Collectors.toList());
    }

    /**
     * Находит все операции в заданном диапазоне дат (включительно).
     * Использует Stream API и isBefore/isAfter.
     */
    @Override
    public List<Operation> findByDateBetween(LocalDate start, LocalDate end) {
        return storage.values().stream()
                .filter(operation -> {
                    LocalDate opDate = operation.getDate();
                    return !opDate.isBefore(start) && !opDate.isAfter(end);
                })
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }
}