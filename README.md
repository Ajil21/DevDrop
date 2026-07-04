# DevDrop

Anonymous college notes and file-sharing platform.

## Stack

- **Frontend:** Plain HTML, CSS, vanilla JavaScript
- **Backend:** Java 17, Spring Boot 3, Spring Security 6, JWT
- **Database:** MySQL 8 via Spring JDBC (`JdbcTemplate`)

## Local development

### Prerequisites

- Java 17+
- Maven 3.9+
- MySQL 8

### Database

Create a database (or let Spring create it via `createDatabaseIfNotExist=true`):

```sql
CREATE DATABASE devdrop;
```

### Environment variables

| Variable | Description | Default (local) |
|---|---|---|
| `DB_URL` | JDBC URL | `jdbc:mysql://localhost:3306/devdrop?...` |
| `DB_USERNAME` | DB user | `root` |
| `DB_PASSWORD` | DB password | empty |
| `JWT_SECRET` | HMAC secret (min 32 chars) | dev default in properties |
| `CORS_ALLOWED_ORIGIN` | Frontend origin | `http://localhost:8080` |
| `FILE_STORAGE_TYPE` | `local` or `cloud` | `local` |
| `FILE_STORAGE_PATH` | Local upload directory | `./uploads` |
| `PORT` | Server port | `8080` |

### Run

```bash
mvn spring-boot:run
```

Open [http://localhost:8080/index.html](http://localhost:8080/index.html).

### Create an admin user

Register normally, then promote in MySQL:

```sql
UPDATE users SET role = 'ADMIN' WHERE username = 'yourusername';
```

## Docker

```bash
docker build -t devdrop .
docker run -p 8080:8080 \
  -e DB_URL=jdbc:mysql://host.docker.internal:3306/devdrop?useSSL=false \
  -e DB_USERNAME=root \
  -e DB_PASSWORD=secret \
  -e JWT_SECRET=your-production-secret-at-least-32-characters \
  devdrop
```

## API

| Method | Path | Auth |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/auth/me` | JWT |
| GET | `/api/subjects` | Public |
| POST | `/api/subjects` | Admin |
| GET | `/api/notes` | Public |
| GET | `/api/notes/{id}` | Public |
| POST | `/api/notes` | JWT |
| GET | `/api/notes/{id}/download` | Public |
| POST/DELETE | `/api/notes/{id}/like` | JWT |
| GET | `/api/admin/stats` | Admin |
| DELETE | `/api/admin/notes/{id}` | Admin |
| GET | `/api/admin/users` | Admin |
| PUT | `/api/admin/users/{id}/ban` | Admin |

Public note responses never include uploader identity.

## File storage

`FileStorageService` is swappable via `file.storage.type`:

- `local` — `LocalFileStorageService` (default)
- `cloud` — `CloudFileStorageService` stub (implement for S3/GCS/etc.)

## Health check

`GET /actuator/health`
