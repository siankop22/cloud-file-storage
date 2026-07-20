# Cloud File Storage System

A secure backend file-storage service built with Java, Spring Boot, PostgreSQL, Redis, MinIO, Docker, and JWT authentication.

The project allows users to upload, download, organize, share, and delete files through REST APIs.

## Features

* User registration and login
* JWT authentication
* Secure file upload and download
* Folder organization
* File metadata storage
* Role-based access control
* Expiring public sharing links
* Redis caching
* S3-compatible object storage with MinIO
* PostgreSQL database
* Swagger and OpenAPI documentation
* Unit tests
* Docker support

## Technologies

* Java 21
* Spring Boot
* Spring Security
* Spring Data JPA
* PostgreSQL
* Redis
* MinIO
* JWT
* Docker
* Maven
* Swagger/OpenAPI
* JUnit

## Project Structure

```text
cloud-file-storage/
├── src/
│   ├── main/
│   │   ├── java/com/siankop/cloudstorage/
│   │   │   ├── auth/
│   │   │   ├── config/
│   │   │   ├── error/
│   │   │   ├── file/
│   │   │   ├── security/
│   │   │   └── user/
│   │   └── resources/
│   │       └── application.yml
│   └── test/
├── docker-compose.yml
├── pom.xml
├── README.md
└── .gitignore
```

## How the System Works

```text
User request
     ↓
JWT authentication
     ↓
Spring Boot REST API
     ↓
PostgreSQL stores metadata
     ↓
MinIO stores file contents
     ↓
Redis caches file information
```

## Installation

Clone the repository:

```bash
git clone https://github.com/siankop22/cloud-file-storage.git
cd cloud-file-storage
```

## Start PostgreSQL and Redis

Make sure Docker Desktop is running.

```bash
docker compose up -d postgres redis
```

Check the containers:

```bash
docker compose ps
```

## Start MinIO

Install MinIO on macOS:

```bash
brew install minio/stable/minio
```

Create a storage folder:

```bash
mkdir -p ~/minio-data
```

Start MinIO:

```bash
MINIO_ROOT_USER=minioadmin \
MINIO_ROOT_PASSWORD=minioadmin \
minio server ~/minio-data --console-address ":9001"
```

Keep this Terminal window open.

MinIO API:

```text
http://localhost:9000
```

MinIO console:

```text
http://localhost:9001
```

Login:

```text
Username: minioadmin
Password: minioadmin
```

## Run the Tests

```bash
mvn clean test
```

Expected result:

```text
BUILD SUCCESS
```

## Run the Application

```bash
mvn spring-boot:run
```

The application runs at:

```text
http://localhost:8080
```

Swagger documentation:

```text
http://localhost:8080/swagger-ui.html
```

Health check:

```text
http://localhost:8080/actuator/health
```

## API Examples

### Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "Password123!"
  }'
```

### Login

```bash
export TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "Password123!"
  }' | python3 -c 'import sys,json; print(json.load(sys.stdin)["token"])')
```

### Create a Sample File

```bash
echo "Sample file for testing secure upload and download." > sample.txt
```

### Upload a File

```bash
curl -X POST http://localhost:8080/api/files \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@sample.txt" \
  -F "folderPath=/documents"
```

### List Files

```bash
curl http://localhost:8080/api/files \
  -H "Authorization: Bearer $TOKEN"
```

### Download a File

Replace `1` with the file ID.

```bash
curl -L http://localhost:8080/api/files/1/download \
  -H "Authorization: Bearer $TOKEN" \
  -o downloaded-file.txt
```

### Create a Sharing Link

```bash
curl -X POST \
  "http://localhost:8080/api/files/1/share?hours=24" \
  -H "Authorization: Bearer $TOKEN"
```

### Delete a File

```bash
curl -X DELETE http://localhost:8080/api/files/1 \
  -H "Authorization: Bearer $TOKEN"
```

## Database Design

PostgreSQL stores:

* User accounts
* Password hashes
* User roles
* File names
* File sizes
* Content types
* Folder paths
* MinIO object keys
* File ownership
* Sharing tokens
* Sharing expiration times

The actual file contents are stored in MinIO.

## Security

The project includes:

* BCrypt password hashing
* JWT authentication
* Protected API endpoints
* Ownership checks
* Expiring public sharing tokens
* File-name cleaning
* File-size limits
* Exception handling

## Current Limitations

* Folder organization uses folder paths instead of separate folder records
* The project does not include a front-end application
* Sharing permissions are limited to public expiring links
* MinIO runs locally during development
* Production secrets should be stored in environment variables

## Future Improvements

* Add a React front end
* Add shared folders
* Add file version history
* Add search and filtering
* Add file previews
* Add email-based sharing
* Add antivirus scanning
* Add refresh tokens
* Add cloud deployment
* Add integration tests

## Author

**Thang Sian Kop**

* GitHub: https://github.com/siankop22
* LinkedIn: https://www.linkedin.com/in/thang-sian-kop/
