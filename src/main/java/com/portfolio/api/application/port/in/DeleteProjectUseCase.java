package com.portfolio.api.application.port.in;

import java.util.UUID;

public interface DeleteProjectUseCase {

    void deleteProject(UUID id);
}
