INSERT INTO technologies (id, slug, name, category, icon_url)
VALUES ('a1b2c3d4-0001-0001-0001-000000000001', 'java', 'Java', 'LANGUAGE', NULL),
       ('a1b2c3d4-0001-0001-0001-000000000002', 'spring-boot', 'Spring Boot', 'FRAMEWORK', NULL),
       ('a1b2c3d4-0001-0001-0001-000000000003', 'postgresql', 'PostgreSQL', 'DATABASE', NULL),
       ('a1b2c3d4-0001-0001-0001-000000000004', 'docker', 'Docker', 'TOOL', NULL);

INSERT INTO projects (id, slug, name, summary, description, repository_url, live_url, featured, status,
                      display_order, created_at, updated_at, version)
VALUES ('b1b2c3d4-0001-0001-0001-000000000001',
        'portfolio-api',
        'Portfolio API',
        'REST API for managing portfolio projects and technologies.',
        'A production-grade REST API built with Java 21 and Spring Boot 3 using hexagonal architecture.',
        'https://github.com/CarlosJuradoMoreno/portfolio-api',
        NULL,
        TRUE,
        'PUBLISHED',
        1,
        NOW(),
        NOW(),
        0);

INSERT INTO project_technologies (project_id, technology_id)
VALUES ('b1b2c3d4-0001-0001-0001-000000000001', 'a1b2c3d4-0001-0001-0001-000000000001'),
       ('b1b2c3d4-0001-0001-0001-000000000001', 'a1b2c3d4-0001-0001-0001-000000000002'),
       ('b1b2c3d4-0001-0001-0001-000000000001', 'a1b2c3d4-0001-0001-0001-000000000003'),
       ('b1b2c3d4-0001-0001-0001-000000000001', 'a1b2c3d4-0001-0001-0001-000000000004');
