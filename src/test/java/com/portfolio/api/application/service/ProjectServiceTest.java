package com.portfolio.api.application.service;

import com.portfolio.api.application.port.in.CreateProjectUseCase.CreateProjectCommand;
import com.portfolio.api.application.port.in.UpdateProjectUseCase.UpdateProjectCommand;
import com.portfolio.api.application.port.out.ProjectRepository;
import com.portfolio.api.application.port.out.TechnologyRepository;
import com.portfolio.api.domain.exception.ProjectNotFoundException;
import com.portfolio.api.domain.exception.SlugAlreadyExistsException;
import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TechnologyRepository technologyRepository;

    @InjectMocks
    private ProjectService projectService;

    @Test
    void createProject_savesAndReturnsProject() {
        when(projectRepository.existsBySlug("my-project")).thenReturn(false);
        when(technologyRepository.findAllByIds(Set.of())).thenReturn(Set.of());
        when(projectRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Project result = projectService.createProject(new CreateProjectCommand(
                "my-project", "My Project", "A summary", null, null, null,
                false, ProjectStatus.DRAFT, 1, Set.of()
        ));

        assertThat(result.getSlug()).isEqualTo("my-project");
        assertThat(result.getName()).isEqualTo("My Project");
        verify(projectRepository).save(any());
    }

    @Test
    void createProject_whenSlugExists_throwsSlugAlreadyExistsException() {
        when(projectRepository.existsBySlug("my-project")).thenReturn(true);

        assertThatThrownBy(() -> projectService.createProject(new CreateProjectCommand(
                "my-project", "My Project", "A summary", null, null, null,
                false, ProjectStatus.DRAFT, 1, Set.of()
        ))).isInstanceOf(SlugAlreadyExistsException.class);
    }

    @Test
    void deleteProject_whenProjectNotFound_throwsProjectNotFoundException() {
        UUID id = UUID.randomUUID();
        when(projectRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.deleteProject(id))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void updateProject_whenProjectNotFound_throwsProjectNotFoundException() {
        UUID id = UUID.randomUUID();
        when(projectRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.updateProject(id, new UpdateProjectCommand(
                "slug", "Name", "Summary", null, null, null,
                false, ProjectStatus.DRAFT, 1, Set.of()
        ))).isInstanceOf(ProjectNotFoundException.class);
    }

    @Test
    void getPublishedProjectBySlug_whenNotFound_throwsProjectNotFoundException() {
        when(projectRepository.findPublishedBySlug("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getPublishedProjectBySlug("missing"))
                .isInstanceOf(ProjectNotFoundException.class);
    }

    private Project buildProject(UUID id) {
        return new Project(id, "my-project", "My Project", "Summary",
                null, null, null, false, ProjectStatus.DRAFT, 1, Set.of(),
                Instant.now(), Instant.now(), 0L);
    }
}
