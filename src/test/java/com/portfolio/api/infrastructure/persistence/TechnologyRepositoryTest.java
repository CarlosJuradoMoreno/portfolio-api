package com.portfolio.api.infrastructure.persistence;

import com.portfolio.api.infrastructure.persistence.entity.TechnologyEntity;
import com.portfolio.api.infrastructure.persistence.repository.SpringTechnologyRepository;
import com.portfolio.api.domain.model.TechnologyCategory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers
@DataJpaTest
class TechnologyRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("portfolio_test")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.flyway.locations", () -> "classpath:db/migration");
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
    }

    @Autowired
    private SpringTechnologyRepository repository;

    @Test
    void save_persistsTechnology() {
        TechnologyEntity entity = new TechnologyEntity();
        entity.setId(UUID.randomUUID());
        entity.setSlug("java");
        entity.setName("Java");
        entity.setCategory(TechnologyCategory.LANGUAGE);

        TechnologyEntity saved = repository.save(entity);

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId())).isPresent();
    }

    @Test
    void existsBySlug_returnsTrueWhenExists() {
        TechnologyEntity entity = new TechnologyEntity();
        entity.setId(UUID.randomUUID());
        entity.setSlug("unique-slug");
        entity.setName("Unique Tech");
        entity.setCategory(TechnologyCategory.TOOL);
        repository.save(entity);

        assertThat(repository.existsBySlug("unique-slug")).isTrue();
        assertThat(repository.existsBySlug("nonexistent")).isFalse();
    }
}
