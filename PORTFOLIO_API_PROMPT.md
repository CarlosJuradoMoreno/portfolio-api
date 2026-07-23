# Prompt para construir Portfolio API

Actúa como un arquitecto de software y desarrollador sénior especializado en Java y Spring Boot. Quiero construir una API REST profesional para integrarla con mi portfolio y, al mismo tiempo, demostrar conocimientos de arquitectura, calidad de código, seguridad, pruebas, documentación y despliegue.

## Objetivo

Implementa una API independiente llamada `portfolio-api` para administrar y publicar los proyectos y tecnologías mostrados en mi portfolio.

El sistema tendrá dos consumidores:

- El portfolio público, que solamente realizará consultas.
- Un cliente de administración, que podrá crear, modificar y eliminar información autenticándose previamente.

Prioriza una solución clara, mantenible y suficientemente realista para producción. Evita complejidad accidental y abstracciones que no aporten valor.

## Stack técnico

- Java 21.
- Spring Boot 3, usando la última versión estable compatible.
- Maven.
- Spring Web.
- Spring Data JPA.
- Spring Validation.
- Spring Security.
- PostgreSQL.
- Flyway para migraciones.
- MapStruct para mapeos.
- springdoc-openapi para OpenAPI y Swagger UI.
- Spring Boot Actuator.
- JUnit 5, Mockito, AssertJ y Testcontainers.
- ArchUnit para verificar las reglas arquitectónicas.
- Docker y Docker Compose.
- GitHub Actions para integración continua.

Antes de elegir versiones, verifica su compatibilidad. No utilices snapshots, versiones milestone ni dependencias obsoletas.

## Arquitectura

Aplica arquitectura hexagonal, separando claramente:

```text
domain
├── model
├── exception
└── service

application
├── port
│   ├── in
│   └── out
└── service

infrastructure
├── web
│   ├── controller
│   ├── dto
│   ├── mapper
│   └── error
├── persistence
│   ├── entity
│   ├── repository
│   ├── mapper
│   └── adapter
├── security
└── configuration
```

Reglas:

- El dominio no puede depender de Spring, JPA, HTTP ni de infraestructura.
- Los casos de uso se definen como puertos de entrada.
- La persistencia y los servicios externos se definen como puertos de salida.
- Los controladores dependen de los puertos de entrada, no de repositorios.
- Las entidades JPA no son modelos de dominio ni DTO de respuesta.
- No expongas entidades JPA directamente desde la API.
- Usa inyección por constructor.
- Evita lógica de negocio en controladores y adaptadores.
- Añade una prueba ArchUnit que proteja estas dependencias.

## Modelo inicial

### Project

- `id`: UUID.
- `slug`: texto único y apto para URL.
- `name`: texto obligatorio.
- `summary`: descripción corta obligatoria.
- `description`: descripción completa.
- `repositoryUrl`: URL opcional.
- `liveUrl`: URL opcional.
- `featured`: booleano.
- `status`: `DRAFT`, `PUBLISHED` o `ARCHIVED`.
- `displayOrder`: entero.
- `technologies`: conjunto de tecnologías.
- `createdAt`: fecha y hora.
- `updatedAt`: fecha y hora.
- `version`: número para control optimista de concurrencia.

### Technology

- `id`: UUID.
- `slug`: texto único.
- `name`: texto obligatorio.
- `category`: por ejemplo `LANGUAGE`, `FRAMEWORK`, `DATABASE`, `CLOUD` o `TOOL`.
- `iconUrl`: URL opcional.

Define las relaciones y restricciones de base de datos correctamente. Normaliza y valida los valores recibidos.

## Endpoints

Usa el prefijo `/api/v1`.

### Acceso público

```http
GET /api/v1/projects
GET /api/v1/projects/{slug}
GET /api/v1/technologies
```

La consulta de proyectos debe soportar:

- Paginación.
- Ordenación mediante una lista controlada de campos.
- Filtro por tecnología.
- Filtro por proyecto destacado.
- Solamente proyectos publicados para usuarios anónimos.

### Administración

```http
POST   /api/v1/admin/projects
PUT    /api/v1/admin/projects/{id}
DELETE /api/v1/admin/projects/{id}
POST   /api/v1/admin/technologies
PUT    /api/v1/admin/technologies/{id}
DELETE /api/v1/admin/technologies/{id}
```

Protege todos los endpoints administrativos. Para la primera versión, implementa autenticación stateless apropiada para una API y explica la decisión tomada. Los secretos deben proceder de variables de entorno y nunca incluirse en Git.

## Contrato HTTP

- Devuelve códigos HTTP semánticamente correctos.
- Usa `application/problem+json` y Problem Details conforme a RFC 9457 para los errores.
- Centraliza el tratamiento de excepciones.
- Incluye validaciones de entrada y mensajes claros.
- Distingue entre errores de validación, recursos inexistentes, conflictos y fallos internos.
- No reveles trazas, consultas SQL ni información sensible.
- Define respuestas estables mediante DTO.
- Documenta todos los endpoints, parámetros, respuestas y esquemas en OpenAPI.

## Persistencia

- Configura PostgreSQL para desarrollo y producción.
- Gestiona todo el esquema con migraciones Flyway versionadas.
- Incluye índices y restricciones de unicidad.
- Evita el problema N+1.
- Desactiva `open-in-view`.
- No uses generación automática del esquema en producción.
- Implementa bloqueo optimista mediante el campo `version`.
- Añade datos de demostración de forma controlada, sin contaminar producción.

## Seguridad

- Configura CORS mediante una lista de orígenes permitidos en variables de entorno.
- Aplica principio de mínimo privilegio.
- Valida y limita el tamaño de los datos de entrada.
- No expongas credenciales, claves ni detalles internos en logs.
- Documenta cómo autenticarse desde Swagger y desde un cliente HTTP.
- Explica qué medidas adicionales serían necesarias para una administración pública en producción.

## Observabilidad

- Expón health checks mediante Actuator.
- No publiques endpoints sensibles de Actuator.
- Añade logs estructurados y un identificador de correlación por petición.
- Incluye un endpoint de disponibilidad adecuado para la plataforma de alojamiento.

## Pruebas

Implementa:

- Pruebas unitarias del dominio y de los casos de uso.
- Pruebas de controladores con MockMvc.
- Pruebas de repositorios y migraciones con PostgreSQL real mediante Testcontainers.
- Pruebas de integración de los principales flujos.
- Pruebas de autorización para endpoints públicos y administrativos.
- Prueba ArchUnit para las reglas de arquitectura.

No sustituyas PostgreSQL por H2 en las pruebas de persistencia.

## Desarrollo local y despliegue

Incluye:

- `Dockerfile` multi-stage, ejecutado por un usuario sin privilegios.
- `compose.yaml` para iniciar API y PostgreSQL localmente.
- `.env.example` sin secretos reales.
- Perfiles de configuración razonables.
- Health check del contenedor.
- Cierre ordenado de la aplicación.
- Workflow de GitHub Actions que compile, ejecute pruebas y valide el proyecto.

## Documentación

Crea un `README.md` que contenga:

- Propósito del proyecto.
- Stack y decisiones principales.
- Instrucciones para ejecutar localmente.
- Variables de entorno.
- Comandos Maven y Docker.
- Ejemplos de peticiones con `curl`.
- Enlaces a Swagger UI y OpenAPI.
- Estrategia de autenticación.
- Estrategia de pruebas.
- Diagrama C4 de contexto y contenedores mediante Mermaid.
- Limitaciones conocidas y posibles evoluciones.

Crea también registros ADR para, como mínimo:

1. Elección de arquitectura hexagonal.
2. Elección de PostgreSQL y Flyway.
3. Estrategia de autenticación.
4. Estrategia de despliegue.

## Forma de trabajo

1. Inspecciona primero el proyecto generado y conserva cualquier configuración válida.
2. Presenta un plan breve antes de modificar archivos.
3. Implementa en incrementos pequeños y coherentes.
4. No inventes resultados de compilación o pruebas.
5. Ejecuta las pruebas después de cada incremento relevante.
6. Si encuentras una decisión ambigua, adopta la opción más sencilla compatible con los requisitos y documenta la decisión.
7. No añadas funcionalidades fuera del alcance sin justificar su utilidad.
8. Al terminar, resume los archivos principales, las decisiones tomadas, las pruebas ejecutadas y cualquier trabajo pendiente.

## Criterios de aceptación

La solución estará completa cuando:

- El proyecto compile con Maven.
- Todas las pruebas pasen.
- La API y PostgreSQL puedan iniciarse con Docker Compose.
- Las migraciones creen una base de datos vacía correctamente.
- Los endpoints públicos funcionen sin autenticación.
- Los endpoints administrativos rechacen peticiones no autorizadas.
- Los errores sigan un contrato Problem Details consistente.
- Swagger documente el contrato completo.
- Las reglas de arquitectura estén verificadas automáticamente.
- El README permita a otra persona ejecutar y entender el proyecto sin contexto adicional.

Empieza inspeccionando el proyecto y propón el plan de implementación. Después implementa la solución completa, verificando cada fase.
