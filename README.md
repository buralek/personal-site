# Haarlem Station

The personal site of Aleksandr Burashnikov, a senior software engineer:
**[buralek.com](https://buralek.com)**.

It is a hand-built portfolio in the Atomic Age style. A space station stands on
Mars, and every past project is a building on its map.

## Stack

| Part           | Built with                                                      |
| -------------- | --------------------------------------------------------------- |
| Frontend       | Angular 22, TypeScript, Vitest                                  |
| Backend        | Java 26, Spring Boot 4, PostgreSQL, Flyway, Testcontainers      |
| Infrastructure | Docker, Helm, k3s, GitHub Actions                               |
| Observability  | Grafana, Prometheus, Loki, Alloy                                |

The backend serves a public REST API, which follows the
[Zalando RESTful API Guidelines](https://opensource.zalando.com/restful-api-guidelines/).
Its [Swagger UI](https://api.buralek.com/swagger-ui) lists every route.

## Repository

| Folder                 | Holds                                                 |
| ---------------------- | ----------------------------------------------------- |
| [frontend/](frontend/) | the Angular application                               |
| [backend/](backend/)   | the Spring Boot API and its database migrations       |
| [infra/](infra/)       | the Helm chart, and the guides for running it         |

## Run it locally

The whole site runs on a local Kubernetes cluster. First install the tools that
[infra/README.md](infra/README.md) lists. Then run:

```bash
cp infra/helm/personal-site/values-local.secrets.yaml.example \
   infra/helm/personal-site/values-local.secrets.yaml
# edit the copy: set your own passwords and tokens

make local-deps local-images local-up
```

The site opens at <http://buralek.localhost>. `make help` lists every other
command.

## Run the tests

```bash
cd frontend && npm ci && npm test
```

```bash
cd backend && mvn test    # needs Docker: the tests start a real PostgreSQL
```

## Deployment

A push to `main` runs the tests and builds the images. A manual GitHub Actions
workflow deploys them to a k3s server. See
[deploy-and-rollback.md](infra/instructions/deploy-and-rollback.md).
