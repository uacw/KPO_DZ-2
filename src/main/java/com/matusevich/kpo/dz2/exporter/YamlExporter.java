package com.matusevich.kpo.dz2.exporter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Стратегия экспорта в YAML.
 */
public class YamlExporter implements Exporter {

    private final ObjectMapper yamlMapper;

    public YamlExporter() {
        this.yamlMapper = new YAMLMapper();
        this.yamlMapper.registerModule(new JavaTimeModule());
    }

    @Override
    public void export(List<?> items, String filePath) throws IOException {
        String yamlContent = yamlMapper.writeValueAsString(items);
        Files.writeString(Paths.get(filePath), yamlContent);
    }
}