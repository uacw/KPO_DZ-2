package com.matusevich.kpo.dz2.repository.impl;

import com.matusevich.kpo.dz2.domain.Category;
import com.matusevich.kpo.dz2.repository.CategoryRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Реализация репозитория категорий в памяти.
 * Потокобезопасна: использует ConcurrentHashMap.
 */
public class InMemoryCategoryRepository implements CategoryRepository {
    // In-memory хранилище
    private final Map<Long, Category> storage = new ConcurrentHashMap<>();

    @Override
    public Optional<Category> findById(Long id) {
        // Optional.ofNullable безопасно обработает null, если map.get() ничего не найдет
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Category> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public void save(Category entity) {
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
