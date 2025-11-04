package com.matusevich.kpo.dz2.repository.impl;
import com.matusevich.kpo.dz2.domain.BankAccount;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Реализация репозитория банковских счетов в памяти.
 * Потокобезопасна: использует ConcurrentHashMap.
 */
public class InMemoryBankAccountRepository implements BankAccountRepository {

    // In-memory хранилище
    private final Map<Long, BankAccount> storage = new ConcurrentHashMap<>();

    @Override
    public Optional<BankAccount> findById(Long id) {
        // Optional.ofNullable безопасно обработает null, если map.get() ничего не найдет
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<BankAccount> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void save(BankAccount entity) {
        // Так как ID управляется фабрикой, мы просто кладем в Map.
        // Это атомарно выполнит или создание или обновление.
        storage.put(entity.getId(), entity);
    }

    @Override
    public void delete(Long id) {
        storage.remove(id);
    }

    @Override
    public void deleteAll() {
        storage.clear();
    }
}