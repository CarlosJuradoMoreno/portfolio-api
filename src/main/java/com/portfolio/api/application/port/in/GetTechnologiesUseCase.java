package com.portfolio.api.application.port.in;

import com.portfolio.api.domain.model.Technology;

import java.util.List;

public interface GetTechnologiesUseCase {

    List<Technology> getAllTechnologies();
}
