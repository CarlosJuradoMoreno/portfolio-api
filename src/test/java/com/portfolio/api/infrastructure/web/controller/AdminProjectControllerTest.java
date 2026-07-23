package com.portfolio.api.infrastructure.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.api.application.port.in.CreateProjectUseCase;
import com.portfolio.api.application.port.in.DeleteProjectUseCase;
import com.portfolio.api.application.port.in.GetProjectsUseCase;
import com.portfolio.api.application.port.in.UpdateProjectUseCase;
import com.portfolio.api.domain.model.Project;
import com.portfolio.api.domain.model.ProjectStatus;
import com.portfolio.api.infrastructure.web.dto.request.CreateProjectRequest;
import com.portfolio.api.infrastructure.web.dto.response.ProjectResponse;
import com.portfolio.api.infrastructure.web.mapper.ProjectWebMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminProjectController.class)
class AdminProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private GetProjectsUseCase getProjectsUseCase;

    @MockitoBean
    private CreateProjectUseCase createProjectUseCase;

    @MockitoBean
    private UpdateProjectUseCase updateProjectUseCase;

    @MockitoBean
    private DeleteProjectUseCase deleteProjectUseCase;

    @MockitoBean
    private ProjectWebMapper mapper;

    @Test
    void createProject_withoutAuth_returns401() throws Exception {
        mockMvc.perform(post("/api/v1/admin/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateProjectJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createProject_withAdminRole_returns201() throws Exception {
        UUID projectId = UUID.randomUUID();
        Project project = buildProject(projectId);
        when(createProjectUseCase.createProject(any())).thenReturn(project);
        when(mapper.toResponse(any())).thenReturn(buildProjectResponse(projectId));

        mockMvc.perform(post("/api/v1/admin/projects")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateProjectJson()))
                .andExpect(status().isCreated());
    }

    @Test
    @WithMockUser(roles = "USER")
    void createProject_withNonAdminRole_returns403() throws Exception {
        mockMvc.perform(post("/api/v1/admin/projects")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validCreateProjectJson()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteProject_withAdminRole_returns204() throws Exception {
        UUID id = UUID.randomUUID();
        mockMvc.perform(delete("/api/v1/admin/projects/" + id).with(csrf()))
                .andExpect(status().isNoContent());
    }

    private String validCreateProjectJson() throws Exception {
        CreateProjectRequest request = new CreateProjectRequest(
                "my-project", "My Project", "A summary", null, null, null,
                false, ProjectStatus.DRAFT, 1, Set.of()
        );
        return objectMapper.writeValueAsString(request);
    }

    private Project buildProject(UUID id) {
        return new Project(id, "my-project", "My Project", "A summary",
                null, null, null, false, ProjectStatus.DRAFT, 1, Set.of(),
                Instant.now(), Instant.now(), 0L);
    }

    private ProjectResponse buildProjectResponse(UUID id) {
        return new ProjectResponse(id, "my-project", "My Project", "A summary",
                null, null, null, false, ProjectStatus.DRAFT, 1, Set.of(),
                Instant.now(), Instant.now(), 0L);
    }
}
