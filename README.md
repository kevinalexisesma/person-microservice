# person-microservice

API para guardar y consultar personas. Arquitectura hexagonal con el scaffold de Bancolombia, Java 25, Spring Boot y PostgreSQL.

| Endpoint | Respuestas |
|---|---|
| `POST /api/v1/persons` | 201, 400, 409 |
| `GET /api/v1/persons/{identityDocument}` | 200, 404 |

## Ejecutar en local

Requiere JDK 25 y Docker. Desde Git Bash:

```bash
cp .env.example .env   # completar DB_USERNAME y DB_PASSWORD
docker compose up -d --wait
set -a; source .env; set +a
./gradlew bootRun
```

## Pruebas

```bash
./gradlew build
```

Las pruebas de integración usan Testcontainers, así que Docker debe estar abierto. La cobertura queda en `build/reports/jacocoHtml/index.html` de cada módulo.
