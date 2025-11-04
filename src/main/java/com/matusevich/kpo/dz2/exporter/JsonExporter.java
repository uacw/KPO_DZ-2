package com.matusevich.kpo.dz2.exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Стратегия экспорта в JSON.
 */
public class JsonExporter implements Exporter {

    private final ObjectMapper objectMapper;

    public JsonExporter() {
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule()) // Для дат
                .enable(com.fasterxml.jackson.databind.SerializationFeature.INDENT_OUTPUT); // Красивый JSON
    }

    @Override
    public void export(List<?> items, String filePath) throws IOException {
        String jsonContent = objectMapper.writeValueAsString(items);
        Files.writeString(Paths.get(filePath), jsonContent);
    }
}