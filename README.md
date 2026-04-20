# TMF620 Product Catalog Spring Boot Sample

This project is a Spring Boot implementation skeleton for TM Forum TMF620 Product Catalog Management.

## Stack
- Java 21
- Spring Boot 3
- Maven
- Springdoc OpenAPI (Swagger UI)
- PostgreSQL + Flyway + Spring Data JPA

## Project Structure
- API controller: `src/main/java/com/example/tmf620/catalog/controller/ProductCatalogController.java`
- Service abstraction: `src/main/java/com/example/tmf620/catalog/service/CatalogService.java`
- In-memory service: `src/main/java/com/example/tmf620/catalog/service/CatalogStoreService.java`
- DB service: `src/main/java/com/example/tmf620/catalog/service/CatalogDbService.java`
- Flyway migration: `src/main/resources/db/migration/V1__tmf620_catalog_schema.sql`
- DB config: `src/main/resources/application-db.properties`
- In-memory profile config: `src/main/resources/application-inmemory.properties`
- Postman collection: `postman/tmf620-product-catalog.postman_collection.json`

## Prerequisites
1. Java 21 installed and available in PATH.
2. Maven installed and available in PATH.
3. Optional for DB mode: Docker Desktop running.

Verify:

```powershell
java -version
mvn -version
docker --version
```

## Profiles
- Default profile: `inmemory`
- Database profile: `db`

The active profile is controlled by:

```properties
APP_PROFILE
```

## Run In-Memory Mode (Recommended First)
1. Open terminal in project root.
2. Run:

```powershell
Set-Location "C:\Users\Ashish Naidu\tmf620-product-catalog"
$env:APP_PROFILE="inmemory"
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"
```

3. Open API docs:
- Swagger UI: http://localhost:8081/swagger-ui.html
- OpenAPI JSON: http://localhost:8081/v3/api-docs

4. Base API path:
- `/tmf-api/productCatalogManagement/v4`

## Run Database Mode
1. Start PostgreSQL:

```powershell
Set-Location "C:\Users\Ashish Naidu\tmf620-product-catalog"
docker compose up -d
```

2. Run application in DB profile:

```powershell
$env:APP_PROFILE="db"
mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082"
```

3. Open API docs:
- Swagger UI: http://localhost:8082/swagger-ui.html
- OpenAPI JSON: http://localhost:8082/v3/api-docs

4. Stop DB container:

```powershell
docker compose down
```

## Build and Test
Run tests in in-memory profile:

```powershell
Set-Location "C:\Users\Ashish Naidu\tmf620-product-catalog"
$env:APP_PROFILE="inmemory"
mvn test
```

## Postman
1. Open Postman.
2. Import file:
	 `postman/tmf620-product-catalog.postman_collection.json`
3. Set collection variable `baseUrl`:
- `http://localhost:8081` for in-memory mode
- `http://localhost:8082` for db mode
4. Execute requests in this order for best results:
- Create ProductSpecification
- Create Category
- Create ProductOffering
- Create ProductOfferingPrice

The collection auto-saves returned IDs to variables.

## Implemented Endpoints
- `GET/POST /catalog`
- `GET/PATCH /catalog/{id}`
- `GET/POST /category`
- `GET/PATCH /category/{id}`
- `GET/POST /productSpecification`
- `GET/PATCH /productSpecification/{id}`
- `GET/POST /productOffering`
- `GET/PATCH /productOffering/{id}`
- `GET/POST /productOfferingPrice`
- `GET/PATCH /productOfferingPrice/{id}`
- `POST /hub`
- `DELETE /hub?id=...`
- `POST /listener/productCatalogManagementEvent`

## Troubleshooting
1. Port already in use (8080):
- Run on another port, for example 8081 or 8082 using `-Dspring-boot.run.arguments=--server.port=<port>`.

2. `mvn test` fails with PostgreSQL connection refused:
- Ensure tests run with in-memory profile:
	`$env:APP_PROFILE="inmemory"`

3. DB mode timezone error (`Asia/Calcutta`):
- Run with JVM timezone UTC:
	`mvn spring-boot:run "-Dspring-boot.run.arguments=--server.port=8082" "-Dspring-boot.run.jvmArguments=-Duser.timezone=UTC"`

4. Flyway error `Unsupported Database: PostgreSQL 16.x`:
- Use PostgreSQL 15 image in `docker-compose.yml`, or
- Upgrade Flyway modules to a version compatible with your PostgreSQL server.

## Notes
- PATCH uses partial JSON merge behavior.
- Seed data exists in in-memory mode.
- `.env.example` provides sample DB environment values.
