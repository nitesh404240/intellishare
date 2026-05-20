# IntelliShare

IntelliShare is a secure cloud-based file sharing and storage platform built using Spring Boot, React, MySQL, Redis, and AWS S3.

The project focuses on secure file management with features like encrypted uploads, file versioning, sharing permissions, caching, audit logging, and presigned S3 uploads.

---

# Features

## Authentication & Security
- JWT-based authentication
- Role-based authorization
- Secure password encryption
- Spring Security integration
- Rate limiting support
- Secure AWS credential management

## File Management
- Upload files directly to AWS S3
- Presigned URL upload system
- File versioning
- File metadata management
- Soft delete support
- File sharing between users
- Download tracking

## Performance Optimization
- Redis caching integration
- Reduced repeated DB calls
- Faster metadata retrieval
- Optimized API responses

## Audit & Monitoring
- Audit logs for file actions
- Upload/download activity tracking
- User activity monitoring

## Database
- MySQL database integration
- JPA/Hibernate ORM
- Optimized entity relationships

---

# Tech Stack

## Backend
- Java
- Spring Boot
- Spring Security
- Spring Data JPA
- Hibernate
- Redis
- MySQL
- AWS S3

## Frontend
- React
- Vite
- Axios
- Tailwind CSS

---

# Project Structure

```bash
intellishare/
│
├── frontend/                 # React frontend
│
├── src/main/java/            # Spring Boot backend
│
├── src/main/resources/
│   ├── application.yml
│   └── application_local.yml
│
├── pom.xml
└── README.md
```

---

# Environment Configuration

Sensitive credentials are stored in:

```bash
application_local.yml
```

This file is ignored using `.gitignore`.

Example:

```yml
aws:
  accessKey: YOUR_ACCESS_KEY
  secretKey: YOUR_SECRET_KEY
  region: us-east-1
  bucketName: your-bucket
```

---

# Setup Instructions

## Backend Setup

### 1. Clone Repository

```bash
git clone https://github.com/nitesh404240/intellishare.git
```

### 2. Configure MySQL

Create database:

```sql
CREATE DATABASE intellishare_db;
```

### 3. Configure `application_local.yml`

Add:
- MySQL credentials
- AWS credentials
- JWT secret

### 4. Run Backend

```bash
mvn spring-boot:run
```

Backend runs on:

```bash
http://localhost:8080
```

---

# Frontend Setup

Go to frontend directory:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Run frontend:

```bash
npm run dev
```

Frontend runs on:

```bash
http://localhost:5173
```

---

# Redis Setup

Install Redis locally and run:

```bash
redis-server
```

Caching is used for:
- File metadata retrieval
- Faster repeated downloads
- Reduced database load

---

# API Highlights

## Authentication
- Register user
- Login user
- JWT token generation

## Files
- Generate presigned upload URL
- Upload file to S3
- Confirm upload
- Download files
- Share files
- File versioning

---

# Security Features

- Presigned S3 upload URLs
- JWT authentication
- Password hashing
- Hidden AWS credentials
- Protected API endpoints
- Soft delete system

---

# Future Improvements

- Folder management
- Real-time collaboration
- File preview support
- Email notifications
- Multi-file upload
- Admin dashboard
- Docker deployment
- Kubernetes support

---

# Author

Nitesh Choudhary

---

# License

This project is developed for educational and learning purposes.
