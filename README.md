# Cloud File Storage System

A backend project using:

- Java 21 and Spring Boot
- PostgreSQL for users and file metadata
- MinIO for S3-compatible object storage
- Redis for metadata caching
- JWT authentication
- Secure share links
- Swagger/OpenAPI
- JUnit tests

## Run

```bash
docker compose up -d
mvn test
mvn spring-boot:run
```

Swagger:

```text
http://localhost:8080/swagger-ui.html
```

MinIO console:

```text
http://localhost:9001
```

Login for local MinIO:

```text
minioadmin
minioadmin
```

## Test with curl

Register:

```bash
curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"thang@example.com","password":"Password123!"}'
```

Copy the returned token:

```bash
export TOKEN="PASTE_TOKEN_HERE"
```

Upload:

```bash
echo "Sample file for testing secure upload and download." > sample.txt

curl -X POST http://localhost:8080/api/files \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@sample.txt" \
  -F "folderPath=/interview"
```

List files:

```bash
curl http://localhost:8080/api/files \
  -H "Authorization: Bearer $TOKEN"
```
