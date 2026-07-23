package com.portfolio.api.domain.model;

import java.util.UUID;

public class Technology {

    private UUID id;
    private String slug;
    private String name;
    private TechnologyCategory category;
    private String iconUrl;

    public Technology(UUID id, String slug, String name, TechnologyCategory category, String iconUrl) {
        this.id = id;
        this.slug = slug;
        this.name = name;
        this.category = category;
        this.iconUrl = iconUrl;
    }

    public UUID getId() { return id; }
    public String getSlug() { return slug; }
    public String getName() { return name; }
    public TechnologyCategory getCategory() { return category; }
    public String getIconUrl() { return iconUrl; }

    public void update(String slug, String name, TechnologyCategory category, String iconUrl) {
        this.slug = slug;
        this.name = name;
        this.category = category;
        this.iconUrl = iconUrl;
    }
}
