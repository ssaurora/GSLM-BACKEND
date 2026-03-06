# DDD Publication Service

This module implements the **Public Resource Publication Domain** using Domain-Driven Design (DDD) principles.

## Architecture

It follows a standard 4-layer DDD architecture:

- **API Layer (`api`)**: REST Controllers and DTOs.
- **Application Layer (`application`)**: Application Services, Commands, and orchestration logic.
- **Domain Layer (`domain`)**: The core business logic.
  - **Model**: `Publication` Aggregate Root, `PublicationStatus` State Machine.
  - **Repository**: Interface for persistence.
  - **ACL**: Interfaces for communicating with other domains (Asset).
  - **Events**: Domain events (`PublicationStarted`, `PublicationActivated`, etc.).
- **Infrastructure Layer (`infrastructure`)**:
  - **Persistence**: MongoDB implementation using Spring Data.
  - **ACL**: Implementation of Asset ACL (e.g., via Dubbo).

## Key Features

1.  **State Machine**: Implements the rigorous state machine defined in `publication状态机.md`.
    - DRAFT -> PUBLISHING -> ACTIVE / FAILED
    - ACTIVE -> REVOKING -> REVOKED
    - ACTIVE -> SUSPENDED -> ACTIVE
2.  **Strict Boundaries**: 
    - Does NOT store Asset facts (name, size, etc.).
    - Does NOT modify Asset directly.
    - Uses ACL to check `PublicationConstraint` from Asset Domain.
3.  **Idempotency & Auditing**:
    - Tracks `publishedAt`, `revokedAt`, `failReason`.
    - Emits Domain Events for integration.

## Usage

### Publish an Asset

```http
POST /publications
Content-Type: application/json

{
  "assetId": "12345",
  "publisherId": "user_001",
  "type": "FILE"
}
```

### Revoke a Publication

```http
POST /publications/{id}/revoke
Content-Type: application/json

{
  "operatorId": "admin_001"
}
```
