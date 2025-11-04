package com.matusevich.kpo.dz2.exporter;

import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Стратегия экспорта в CSV.
 * Использует Jackson CsvMapper.
 */
public class CsvExporter implements Exporter {

    private final CsvMapper csvMapper;

    public CsvExporter() {
        this.csvMapper = new CsvMapper();
        this.csvMapper.registerModule(new JavaTimeModule()); // Для дат
        // Отключаем запись дат как timestamp и разбиение на составляющие
        this.csvMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public void export(List<?> items, String filePath) throws IOException {
        if (items.isEmpty()) {
            return; // Нечего экспортировать
        }

        // 1. Берем первый элемент, чтобы понять, какой класс мы экспортируем
        Class<?> itemType = items.get(0).getClass();

        // 2. Jackson создает "схему" (заголовки) на основе полей класса
        CsvSchema schema = csvMapper.schemaFor(itemType).withHeader();

        // 3. Создаем "писателя" (Writer) с этой схемой
        ObjectWriter writer = csvMapper.writer(schema);

        // 4. Записываем все данные в файл
        String csvContent = writer.writeValueAsString(items);
        Files.writeString(Paths.get(filePath), csvContent);
    }
}