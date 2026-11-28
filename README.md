# central-neuro-proof

A small product-stock service (Spring Boot 3.5, Java 21) used to prove Central Neuro's capabilities on **real** runs (GitHub Actions,
GHCR, EC2, Jira), not with stand-ins. Every case below is planted on purpose.

| Case | Where | What the agent must do for real |
|---|---|---|
| Tests written the Spring Boot 3 way (`@MockBean`, an injected `TestRestTemplate`) | `src/test` on `main` | upgrade to 4.0 and repair the tests the upgrade breaks, without weakening them |
| springdoc 2.x (not managed by Spring Boot, incompatible with Boot 4) | `pom.xml` on `main` | notice the breakage and fix the dependency |
| An OpenAPI document at `/v3/api-docs` | runtime | ZAP's OpenAPI scan of both versions |
| A planted stock bug | branch `proof/planted-bug` | find the red original and repair it before the ticket's change |

API: `POST /api/products`, `GET /api/products/{id}`, `GET /api/products`, `PUT /api/products/{id}/stock` with `{"delta": n}`.
Health: `/actuator/health`. Database: H2 in memory unless `SPRING_DATASOURCE_*` point at PostgreSQL.
