# DevDrop

DevDrop is a full-stack web application that allows students to upload, browse, and download academic notes. It provides secure authentication, subject-wise organization, and role-based access for users and administrators.

## Features

- Secure user authentication using JWT
- Upload and download notes
- Browse notes by subject
- Like notes
- Download tracking
- Admin dashboard for content moderation

## Tech Stack

**Frontend**
- HTML
- CSS
- JavaScript

**Backend**
- Java 17
- Spring Boot
- Spring Security
- JWT
- JdbcTemplate

**Database**
- MySQL

**Build Tool**
- Maven

## Getting Started

### Prerequisites

- Java 17+
- Maven
- MySQL

### Clone the repository

```bash
git clone <repository-url>
cd DevDrop
```

### Create the database

```sql
CREATE DATABASE devdrop;
```

### Configure

Update your database credentials and JWT secret in `application.properties`.

### Run

```bash
mvn spring-boot:run
```

Visit:

```
http://localhost:8080
```

## Project Structure

```
src
├── controller
├── service
├── dao
├── model
├── dto
├── security
└── config
```

## Future Improvements

- Search notes
- File preview
- Pagination
- Email verification
- Bookmark notes

---
Built using Spring Boot and MySQL as a backend learning project.

## Team Project

This project was developed collaboratively. This repository reflects the latest version of the project along with my contributions.
