package com.matusevich.kpo.dz2.importer;

import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.util.List;

public class CsvImporter extends AbstractDataImporter {

    private final CsvMapper csvMapper;

    @Inject
    public CsvImporter(BankAccountRepository bankAccountRepo,
                       CategoryRepository categoryRepo,
                       OperationRepository operationRepo,
                       DomainFactory domainFactory) {
        super(bankAccountRepo, categoryRepo, operationRepo, domainFactory);
        this.csvMapper = new CsvMapper();
        this.csvMapper.registerModule(new JavaTimeModule());
        // Отключаем запись дат как timestamp и разбиение на составляющие
        this.csvMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    protected <T> List<T> parse(String content, Class<T> type) throws Exception {
        // CsvSchema с заголовком
        CsvSchema schema = csvMapper.schemaFor(type).withHeader();
        ObjectReader reader = csvMapper.readerFor(type).with(schema);
        return reader.<T>readValues(content).readAll();
    }
}