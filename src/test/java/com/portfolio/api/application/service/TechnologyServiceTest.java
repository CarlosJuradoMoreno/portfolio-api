package com.portfolio.api.application.service;

import com.portfolio.api.application.port.in.CreateTechnologyUseCase.CreateTechnologyCommand;
import com.portfolio.api.application.port.out.TechnologyRepository;
import com.portfolio.api.domain.exception.SlugAlreadyExistsException;
import com.portfolio.api.domain.exception.TechnologyNotFoundException;
import com.portfolio.api.domain.model.Technology;
import com.portfolio.api.domain.model.TechnologyCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TechnologyServiceTest {

    @Mock
    private TechnologyRepository technologyRepository;

    @InjectMocks
    private TechnologyService technologyService;

    @Test
    void createTechnology_savesAndReturnsTechnology() {
        when(technologyRepository.existsBySlug("java")).thenReturn(false);
        when(technologyRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Technology result = technologyService.createTechnology(
                new CreateTechnologyCommand("java", "Java", TechnologyCategory.LANGUAGE, null));

        assertThat(result.getSlug()).isEqualTo("java");
        assertThat(result.getName()).isEqualTo("Java");
    }

    @Test
    void createTechnology_whenSlugExists_throwsSlugAlreadyExistsException() {
        when(technologyRepository.existsBySlug("java")).thenReturn(true);

        assertThatThrownBy(() -> technologyService.createTechnology(
                new CreateTechnologyCommand("java", "Java", TechnologyCategory.LANGUAGE, null)))
                .isInstanceOf(SlugAlreadyExistsException.class);
    }

    @Test
    void deleteTechnology_whenNotFound_throwsTechnologyNotFoundException() {
        UUID id = UUID.randomUUID();
        when(technologyRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> technologyService.deleteTechnology(id))
                .isInstanceOf(TechnologyNotFoundException.class);
    }
}
