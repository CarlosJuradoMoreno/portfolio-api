package com.portfolio.api.infrastructure.web.controller;

import com.portfolio.api.application.port.in.GetProjectBySlugUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase;
import com.portfolio.api.domain.exception.ProjectNotFoundException;
import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;
import com.portfolio.api.infrastructure.web.mapper.ProjectWebMapper;
import com.portfolio.api.infrastructure.web.dto.response.ProjectResponse;
import com.portfolio.api.infrastructure.web.dto.response.ProjectSummaryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PublicProjectController.class)
class PublicProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GetProjectsUseCase getProjectsUseCase;

    @MockitoBean
    private GetProjectBySlugUseCase getProjectBySlugUseCase;

    @MockitoBean
    private ProjectWebMapper mapper;

    @Test
    void listProjects_returns200WithPage() throws Exception {
        Project project = buildProject();
        when(getProjectsUseCase.getPublishedProjects(any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(project)));
        when(mapper.toSummaryResponse(any())).thenReturn(
                new ProjectSummaryResponse(project.getId(), project.getSlug(), project.getName(),
                        project.getSummary(), false, ProjectStatus.PUBLISHED, 1, Set.of(),
                        Instant.now(), Instant.now()));

        mockMvc.perform(get("/api/v1/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].slug").value("my-project"));
    }

    @Test
    void getProject_whenNotFound_returns404() throws Exception {
        when(getProjectBySlugUseCase.getPublishedProjectBySlug("missing"))
                .thenThrow(new ProjectNotFoundException("missing"));

        mockMvc.perform(get("/api/v1/projects/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Resource Not Found"));
    }

    private Project buildProject() {
        return new Project(UUID.randomUUID(), "my-project", "My Project", "A summary",
                null, null, null, false, ProjectStatus.PUBLISHED, 1, Set.of(),
                Instant.now(), Instant.now(), 0L);
    }
}
