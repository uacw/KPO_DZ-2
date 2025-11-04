package com.matusevich.kpo.dz2.config;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;
import com.google.inject.multibindings.MapBinder;
import com.matusevich.kpo.dz2.domain.DomainFactory;
import com.matusevich.kpo.dz2.exporter.CsvExporter;
import com.matusevich.kpo.dz2.exporter.Exporter;
import com.matusevich.kpo.dz2.exporter.JsonExporter;
import com.matusevich.kpo.dz2.exporter.YamlExporter;
import com.matusevich.kpo.dz2.facade.AccountFacade;
import com.matusevich.kpo.dz2.facade.AnalyticsFacade;
import com.matusevich.kpo.dz2.facade.CategoryFacade;
import com.matusevich.kpo.dz2.facade.OperationFacade;
import com.matusevich.kpo.dz2.importer.AbstractDataImporter;
import com.matusevich.kpo.dz2.importer.CsvImporter;
import com.matusevich.kpo.dz2.importer.JsonImporter;
import com.matusevich.kpo.dz2.importer.YamlImporter;
import com.matusevich.kpo.dz2.repository.BankAccountRepository;
import com.matusevich.kpo.dz2.repository.CategoryRepository;
import com.matusevich.kpo.dz2.repository.OperationRepository;
import com.matusevich.kpo.dz2.repository.impl.InMemoryBankAccountRepository;
import com.matusevich.kpo.dz2.repository.impl.InMemoryCategoryRepository;
import com.matusevich.kpo.dz2.repository.impl.InMemoryOperationRepository;

/**
 * Главный модуль конфигурации Guice (аналог AppModule в Hilt).
 * Описывает "рецепты" для создания всех зависимостей в приложении.
 */
public class AppModule extends AbstractModule {

    @Override
    protected void configure() {
        // --- 1. Базовые сервисы (Синглтоны) ---
        // Фабрика
        bind(DomainFactory.class).in(Scopes.SINGLETON);
        // Репозитории (биндим интерфейс к его реализации)
        bind(BankAccountRepository.class).to(InMemoryBankAccountRepository.class).in(Scopes.SINGLETON);
        bind(CategoryRepository.class).to(InMemoryCategoryRepository.class).in(Scopes.SINGLETON);
        bind(OperationRepository.class).to(InMemoryOperationRepository.class).in(Scopes.SINGLETON);


        // --- 2. Фасады (Синглтоны) ---
        // Guice сам найдет их @Inject конструкторы и создаст их.
        // Нам достаточно просто их "зарегистрировать".
        bind(AccountFacade.class).in(Scopes.SINGLETON);
        bind(CategoryFacade.class).in(Scopes.SINGLETON);
        bind(OperationFacade.class).in(Scopes.SINGLETON);
        bind(AnalyticsFacade.class).in(Scopes.SINGLETON);


        // --- 3. Стратегии (Импортеры и Экспортеры) ---
        // Здесь мы используем MapBinder, чтобы "собрать" Map зависимостей.
        // Биндим Map<String, Exporter>
        MapBinder<String, Exporter> exporterBinder = MapBinder.newMapBinder(binder(), String.class, Exporter.class);
        exporterBinder.addBinding("json").to(JsonExporter.class);
        exporterBinder.addBinding("csv").to(CsvExporter.class);
        exporterBinder.addBinding("yaml").to(YamlExporter.class);
        // Биндим Map<String, AbstractImporter>
        MapBinder<String, AbstractDataImporter> importerBinder = MapBinder.newMapBinder(binder(), String.class, AbstractDataImporter.class);
        importerBinder.addBinding("json").to(JsonImporter.class);
        importerBinder.addBinding("csv").to(CsvImporter.class);
        importerBinder.addBinding("yaml").to(YamlImporter.class);

        // --- 4. Команды ---
        // Мы не биндим команды как синглтоны, потому что они представляют
        // собой действия. Мы будем запрашивать их "свежие" экземпляры в Main.
        // Guice все равно знает, как их создать, благодаря @Inject конструкторам.
    }
}