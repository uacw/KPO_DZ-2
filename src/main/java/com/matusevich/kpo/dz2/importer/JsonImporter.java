package com.matusevich.kpo.dz2.importer;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.inject.Inject;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;

import java.util.List;

public class JsonImporter extends AbstractDataImporter {

    private final ObjectMapper objectMapper;

    @Inject
    public JsonImporter(BankAccountRepository bankAccountRepo,
                        CategoryRepository categoryRepo,
                        OperationRepository operationRepo,
                        DomainFactory domainFactory) {
        super(bankAccountRepo, categoryRepo, operationRepo, domainFactory);
        this.objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Override
    protected <T> List<T> parse(String content, Class<T> type) throws Exception {
        // Jackson-магия для парсинга generic List<T>
        JavaType javaType = objectMapper.getTypeFactory().constructCollectionType(List.class, type);
        return objectMapper.readValue(content, javaType);
    }
}