package com.portfolio.api.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ProjectTest {

    @Test
    void isPublished_whenStatusIsPublished_returnsTrue() {
        Project project = buildProject(ProjectStatus.PUBLISHED);
        assertThat(project.isPublished()).isTrue();
    }

    @Test
    void isPublished_whenStatusIsDraft_returnsFalse() {
        Project project = buildProject(ProjectStatus.DRAFT);
        assertThat(project.isPublished()).isFalse();
    }

    @Test
    void update_changesFieldsAndUpdatesTimestamp() {
        Instant before = Instant.now().minusSeconds(1);
        Project project = buildProject(ProjectStatus.DRAFT);

        project.update("new-slug", "New Name", "New summary", null,
                null, null, true, ProjectStatus.PUBLISHED, 2, Set.of());

        assertThat(project.getSlug()).isEqualTo("new-slug");
        assertThat(project.getName()).isEqualTo("New Name");
        assertThat(project.getStatus()).isEqualTo(ProjectStatus.PUBLISHED);
        assertThat(project.isFeatured()).isTrue();
        assertThat(project.getUpdatedAt()).isAfter(before);
    }

    @Test
    void getTechnologies_returnsDefensiveCopy() {
        Technology tech = new Technology(UUID.randomUUID(), "java", "Java", TechnologyCategory.LANGUAGE, null);
        Project project = buildProject(ProjectStatus.DRAFT, Set.of(tech));

        Set<Technology> technologies = project.getTechnologies();
        technologies.clear();

        assertThat(project.getTechnologies()).hasSize(1);
    }

    private Project buildProject(ProjectStatus status) {
        return buildProject(status, Set.of());
    }

    private Project buildProject(ProjectStatus status, Set<Technology> technologies) {
        return new Project(UUID.randomUUID(), "my-project", "My Project", "A summary",
                null, null, null, false, status, 1, technologies,
                Instant.now(), Instant.now(), 0L);
    }
}
