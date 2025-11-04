package com.matusevich.kpo.dz2.exporter;

import java.io.IOException;
import java.util.List;

/**
 * Паттерн "Стратегия": общий интерфейс для различных стратегий экспорта данных.
 */
public interface Exporter {
    /**
     * Экспортирует список объектов в файл.
     * @param items Список объектов для экспорта.
     * @param filePath Путь к файлу.
     * @throws IOException Если происходит ошибка записи.
     */
    void export(List<?> items, String filePath) throws IOException;
}