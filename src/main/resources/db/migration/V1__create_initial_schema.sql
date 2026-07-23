CREATE TABLE technologies
(
    id       UUID         NOT NULL,
    slug     VARCHAR(100) NOT NULL,
    name     VARCHAR(100) NOT NULL,
    category VARCHAR(50)  NOT NULL,
    icon_url VARCHAR(500),
    CONSTRAINT pk_technologies PRIMARY KEY (id),
    CONSTRAINT uq_technologies_slug UNIQUE (slug)
);

CREATE TABLE projects
(
    id             UUID         NOT NULL,
    slug           VARCHAR(100) NOT NULL,
    name           VARCHAR(200) NOT NULL,
    summary        VARCHAR(500) NOT NULL,
    description    TEXT,
    repository_url VARCHAR(500),
    live_url       VARCHAR(500),
    featured       BOOLEAN      NOT NULL DEFAULT FALSE,
    status         VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    display_order  INTEGER      NOT NULL DEFAULT 0,
    created_at     TIMESTAMPTZ  NOT NULL,
    updated_at     TIMESTAMPTZ  NOT NULL,
    version        BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT pk_projects PRIMARY KEY (id),
    CONSTRAINT uq_projects_slug UNIQUE (slug),
    CONSTRAINT chk_projects_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED'))
);

CREATE TABLE project_technologies
(
    project_id    UUID NOT NULL,
    technology_id UUID NOT NULL,
    CONSTRAINT pk_project_technologies PRIMARY KEY (project_id, technology_id),
    CONSTRAINT fk_project_technologies_project FOREIGN KEY (project_id) REFERENCES projects (id) ON DELETE CASCADE,
    CONSTRAINT fk_project_technologies_technology FOREIGN KEY (technology_id) REFERENCES technologies (id) ON DELETE RESTRICT
);

CREATE INDEX idx_projects_status ON projects (status);
CREATE INDEX idx_projects_featured ON projects (featured);
CREATE INDEX idx_projects_display_order ON projects (display_order);
CREATE INDEX idx_project_technologies_technology_id ON project_technologies (technology_id);
