package com.portfolio.api.application.service;

import com.portfolio.api.application.port.in.CreateTechnologyUseCase;
import com.portfolio.api.application.port.in.DeleteTechnologyUseCase;
import com.portfolio.api.application.port.in.GetTechnologiesUseCase;
import com.portfolio.api.application.port.in.UpdateTechnologyUseCase;
import com.portfolio.api.application.port.out.TechnologyRepository;
import com.portfolio.api.domain.exception.SlugAlreadyExistsException;
import com.portfolio.api.domain.exception.TechnologyNotFoundException;
import com.portfolio.api.domain.model.Technology;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TechnologyService implements
        GetTechnologiesUseCase,
        CreateTechnologyUseCase,
        UpdateTechnologyUseCase,
        DeleteTechnologyUseCase {

    private final TechnologyRepository technologyRepository;

    public TechnologyService(TechnologyRepository technologyRepository) {
        this.technologyRepository = technologyRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Technology> getAllTechnologies() {
        return technologyRepository.findAll();
    }

    @Override
    public Technology createTechnology(CreateTechnologyCommand command) {
        if (technologyRepository.existsBySlug(command.slug())) {
            throw new SlugAlreadyExistsException(command.slug());
        }
        Technology technology = new Technology(
                UUID.randomUUID(),
                command.slug(),
                command.name(),
                command.category(),
                command.iconUrl()
        );
        return technologyRepository.save(technology);
    }

    @Override
    public Technology updateTechnology(UUID id, UpdateTechnologyCommand command) {
        Technology technology = technologyRepository.findById(id)
                .orElseThrow(() -> new TechnologyNotFoundException(id));
        if (technologyRepository.existsBySlugAndIdNot(command.slug(), id)) {
            throw new SlugAlreadyExistsException(command.slug());
        }
        technology.update(command.slug(), command.name(), command.category(), command.iconUrl());
        return technologyRepository.save(technology);
    }

    @Override
    public void deleteTechnology(UUID id) {
        if (technologyRepository.findById(id).isEmpty()) {
            throw new TechnologyNotFoundException(id);
        }
        technologyRepository.deleteById(id);
    }
}
