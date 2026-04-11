# Facebook Backend API

A REST API backend for a Facebook-like social network, built with Spring Boot and Java.

## Tech Stack

- **Java 17** + **Spring Boot 3.2.4**
- **Gradle 8.7** (build tool)
- **Spring Data JPA** + **H2** (in-memory database)
- **Spring Security** + **JWT** (stateless authentication)
- **JaCoCo** (test coverage reporting)
- **Lombok** (boilerplate reduction)

## Getting Started

### Prerequisites

- Java 17+
- Gradle 8.7+ (or use the included Gradle wrapper)

### Run

```bash
# Set JWT secret (optional, falls back to dev default)
export JWT_SECRET="your-secret-key-at-least-256-bits-long"

# Build and run
./gradlew bootRun
```

The server starts at `http://localhost:8080`.

### Test

```bash
./gradlew test
```

Coverage report is generated at `build/reports/jacoco/test/html/index.html`.

## API Endpoints

All endpoints return a unified response format:

```json
{
  "success": true,
  "message": "optional message",
  "data": {}
}
```

### Authentication

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/auth/signup` | Register a new user | No |
| POST | `/api/auth/login` | Login and receive JWT token | No |

**Signup request:**
```json
{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

**Login request:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Auth response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "user": {
    "id": 1,
    "email": "user@example.com",
    "firstName": "John",
    "lastName": "Doe"
  }
}
```

### Users

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| GET | `/api/users/me` | Get current user's profile | Yes |
| PUT | `/api/users/me` | Update current user's profile | Yes |
| GET | `/api/users/{userId}` | Get a user's profile by ID | Yes |
| GET | `/api/users/search?query=` | Search users by name | Yes |

**Update profile request:**
```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "bio": "Hello world",
  "profileImageUrl": "https://example.com/photo.jpg"
}
```

### Posts

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/posts` | Create a new post | Yes |
| GET | `/api/posts/{postId}` | Get a post by ID | Yes |
| PUT | `/api/posts/{postId}` | Update a post (author only) | Yes |
| DELETE | `/api/posts/{postId}` | Delete a post (author only) | Yes |
| GET | `/api/posts/user/{userId}` | Get a user's posts (paginated) | Yes |
| GET | `/api/posts/feed` | Get news feed from friends (paginated) | Yes |

**Create post request:**
```json
{
  "content": "Hello, world!",
  "imageUrl": "https://example.com/image.jpg"
}
```

**Post response includes:**
- Author profile
- Like and comment counts
- `likedByMe` boolean indicating if the current user has liked the post

### Comments

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/posts/{postId}/comments` | Add a comment to a post | Yes |
| GET | `/api/posts/{postId}/comments` | Get comments on a post (paginated) | Yes |
| DELETE | `/api/posts/{postId}/comments/{commentId}` | Delete a comment (author only) | Yes |

**Create comment request:**
```json
{
  "content": "Nice post!"
}
```

### Likes

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/posts/{postId}/like` | Toggle like/unlike on a post | Yes |

Returns `true` if the post was liked, `false` if unliked.

### Friends

| Method | Endpoint | Description | Auth |
|--------|----------|-------------|------|
| POST | `/api/friends/request/{addresseeId}` | Send a friend request | Yes |
| PUT | `/api/friends/request/{friendshipId}/accept` | Accept a friend request | Yes |
| PUT | `/api/friends/request/{friendshipId}/reject` | Reject a friend request | Yes |
| GET | `/api/friends` | List all friends | Yes |
| GET | `/api/friends/requests` | List pending friend requests | Yes |

## Authentication

All endpoints except `/api/auth/**` require a valid JWT token in the `Authorization` header:

```
Authorization: Bearer <token>
```

## Project Structure

```
src/main/java/com/facebook/backend/
  config/          # Security and CORS configuration
  controller/      # REST controllers (Auth, User, Post, Comment, Like, Friendship)
  dto/
    request/       # Request DTOs with validation
    response/      # Response DTOs with entity mapping
  entity/          # JPA entities (User, Post, Comment, PostLike, Friendship)
  exception/       # Custom exceptions and global handler
  repository/      # Spring Data JPA repositories
  security/        # JWT token provider and authentication filter
  service/         # Business logic layer
```

## Configuration

Key settings in `src/main/resources/application.yml`:

| Property | Default | Description |
|----------|---------|-------------|
| `server.port` | `8080` | Server port |
| `jwt.secret` | `${JWT_SECRET}` | JWT signing secret (env variable) |
| `jwt.expiration` | `86400000` | Token expiry in ms (24 hours) |
| `spring.datasource.url` | `jdbc:h2:mem:facebookdb` | Database URL |

## CORS

Configured to allow requests from `http://localhost:3000` (React frontend) with credentials support.
