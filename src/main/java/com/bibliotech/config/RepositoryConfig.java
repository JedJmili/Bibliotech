package com.bibliotech.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

@Configuration
@EnableJpaRepositories(basePackages = "com.bibliotech.repository",
        excludeFilters = @org.springframework.context.annotation.ComponentScan.Filter(
                type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE,
                classes = com.bibliotech.repository.BookDocumentRepository.class
        ))
@EnableReactiveMongoRepositories(basePackages = "com.bibliotech.repository",
        includeFilters = @org.springframework.context.annotation.ComponentScan.Filter(
                type = org.springframework.context.annotation.FilterType.ASSIGNABLE_TYPE,
                classes = com.bibliotech.repository.BookDocumentRepository.class
        ))
public class RepositoryConfig {
}
