package com.matusevich.kpo.dz2.repository;

import java.util.List;
import java.util.Optional;

/**
 * Универсальный (Generic) интерфейс репозитория для CRUD-операций.
 * @param <T> Тип сущности
 * @param <ID> Тип идентификатора этой сущности
 */
public interface Repository<T, ID> {

    /**
     * Находит сущность по ее ID.
     * @param id Уникальный идентификатор.
     * @return Optional, содержащий сущность, или пустой, если не найдено.
     */
    Optional<T> findById(ID id);

    /**
     * Возвращает список всех сущностей в репозитории.
     * @return List всех сущностей.
     */
    List<T> findAll();

    /**
     * Сохраняет сущность (создает новую или обновляет существующую).
     * @param entity Сущность для сохранения.
     */
    void save(T entity);

    /**
     * Удаляет сущность по ее ID.
     * @param id Идентификатор сущности для удаления.
     */
    void delete(ID id);

    /**
     * Удаляет все сущности из репозитория.
     */
    void deleteAll();
}