package com.matusevich.kpo.dz2.facade;

import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.Category;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.domain.OperationType;
import com.matusevich.kpo.dz2.repository.CategoryRepository;

import java.util.List;
import java.util.Optional;

/**
 * Паттерн "Фасад" для управления Категориями.
 * Скрывает сложность взаимодействия между фабрикой и репозиторием.
 */
public class CategoryFacade {

    private final DomainFactory factory;
    private final CategoryRepository repository;

    @Inject
    public CategoryFacade(DomainFactory factory, CategoryRepository repository) {
        this.factory = factory;
        this.repository = repository;
    }

    /**
     * Создает новую категорию и сохраняет ее.
     * @param name Название категории.
     * @param type Тип (Доход/Расход).
     * @return Созданная Category.
     */
    public Category createCategory(String name, OperationType type) {
        // Логика создания и сохранения инкапсулирована здесь
        Category category = factory.createCategory(name, type);
        repository.save(category);
        return category;
    }

    /**
     * Возвращает список всех категорий.
     * @return List<Category>
     */
    public List<Category> getAllCategories() {
        return repository.findAll();
    }

    /**
     * Находит категорию по ID.
     * @param id ID категории.
     * @return Optional<Category>
     */
    public Optional<Category> getCategoryById(long id) {
        return repository.findById(id);
    }

    /**
     * Удаляет категорию.
     * (Примечание: в реальной системе тут была бы проверка,
     * не используется ли эта категория в каких-либо операциях)
     * @param id ID категории для удаления.
     */
    public void deleteCategory(long id) {
        repository.delete(id);
    }
}