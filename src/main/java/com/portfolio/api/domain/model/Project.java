package com.portfolio.api.domain.model;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class Project {

    private UUID id;
    private String slug;
    private String name;
    private String summary;
    private String description;
    private String repositoryUrl;
    private String liveUrl;
    private boolean featured;
    private ProjectStatus status;
    private int displayOrder;
    private Set<Technology> technologies;
    private Instant createdAt;
    private Instant updatedAt;
    private Long version;

    public Project(UUID id, String slug, String name, String summary, String description,
                   String repositoryUrl, String liveUrl, boolean featured, ProjectStatus status,
                   int displayOrder, Set<Technology> technologies, Instant createdAt,
                   Instant updatedAt, Long version) {
        this.id = id;
        this.slug = slug;
        this.name = name;
        this.summary = summary;
        this.description = description;
        this.repositoryUrl = repositoryUrl;
        this.liveUrl = liveUrl;
        this.featured = featured;
        this.status = status;
        this.displayOrder = displayOrder;
        this.technologies = technologies != null ? new HashSet<>(technologies) : new HashSet<>();
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.version = version;
    }

    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public String getSummary() { return summary; }
    public String getDescription() { return description; }
    public String getRepositoryUrl() { return repositoryUrl; }
    public String getLiveUrl() { return liveUrl; }
    public boolean isFeatured() { return featured; }
    public ProjectStatus getStatus() { return status; }
    public int getDisplayOrder() { return displayOrder; }
    public Set<Technology> getTechnologies() { return new HashSet<>(technologies); }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Long getVersion() { return version; }

    public boolean isPublished() {
        return ProjectStatus.PUBLISHED.equals(status);
    }

    public void update(String slug, String name, String summary, String description,
                       String repositoryUrl, String liveUrl, boolean featured,
                       ProjectStatus status, int displayOrder, Set<Technology> technologies) {
        this.slug = slug;
        this.name = name;
        this.summary = summary;
        this.description = description;
        this.repositoryUrl = repositoryUrl;
        this.liveUrl = liveUrl;
        this.featured = featured;
        this.status = status;
        this.displayOrder = displayOrder;
        this.technologies = technologies != null ? new HashSet<>(technologies) : new HashSet<>();
        this.updatedAt = Instant.now();
    }
}
