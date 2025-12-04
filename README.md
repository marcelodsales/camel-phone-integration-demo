# Camel Service Gateway - Integration PoC

Service gateway implementation using Apache Camel and Quarkus, demonstrating Enterprise Integration Patterns (EIPs) for orchestrating heterogeneous backend services.

## Context

This PoC showcases how Apache Camel acts as an integration layer between a consumer application and multiple backend providers with different protocols:

- **Provider 1 (phone-owner-provider)**: REST/JSON service with OIDC authentication and MongoDB
- **Provider 2 (phone-charge-provider)**: SOAP/XML service with PostgreSQL
- **Gateway (phone-gateway)**: Camel route orchestrating both providers and transforming data into a canonical model

The gateway aggregates phone usage data (owner info + call records) from both providers in parallel, applies transformations, and returns a unified JSON response.

## Apache Camel

[Apache Camel](https://camel.apache.org/) is an open-source integration framework that implements Enterprise Integration Patterns. It provides a rule-based routing and mediation engine with support for 300+ protocols and data formats, enabling seamless system integration through declarative routing DSL.

## Architecture Overview

```mermaid
graph TB
    Client[Client] -->|GET /phone-usage/:phoneNumber| Gateway[phone-gateway<br/>Camel Route]
    
    Gateway -->|Multicast| Split{Parallel<br/>Processing}
    
    Split -->|REST GET| Owner[phone-owner-provider<br/>REST API]
    Split -->|SOAP POST| Charge[phone-charge-provider<br/>SOAP Service]
    
    Owner -->|JSON| Transform1[Message Translator<br/>Name & Address Unification]
    Charge -->|XML| Transform2[Message Translator<br/>XML→JSON + Decimal Rounding]
    
    Transform1 --> Aggregator[Aggregator<br/>Merge Results]
    Transform2 --> Aggregator
    
    Aggregator -->|Canonical JSON| Client
    
    Owner -.->|Dev Services| MongoDB[(MongoDB)]
    Owner -.->|Dev Services| Keycloak[Keycloak<br/>OIDC]
    Charge -.->|Dev Services| PostgreSQL[(PostgreSQL)]
```

## Enterprise Integration Patterns Implemented

### 1. Content Enricher
The gateway enriches the request context by fetching data from both external providers.

### 2. Multicast + Parallel Processing
Single request fans out to multiple providers simultaneously for better performance.

```mermaid
graph LR
    A[Single Request] --> B{Multicast}
    B -->|Parallel| C[Provider 1]
    B -->|Parallel| D[Provider 2]
    C --> E[Aggregator]
    D --> E
```

### 3. Aggregator
Combines responses from both providers into a single unified message.

### 4. Message Translator
Transforms external formats into the internal canonical model:

- **From Provider 1**: `firstName + middleName + lastName` → `fullName`; `street + number + postalCode` → `address`
- **From Provider 2**: XML → JSON; 4 decimals → 2 decimals (ROUND UP)

```mermaid
graph LR
    A[External<br/>Format] --> B[Message<br/>Translator]
    B --> C[Canonical<br/>Format]
    
    D[Provider 1<br/>Split Names] --> E[Transformer]
    E --> F[Unified<br/>Full Name]
    
    G[Provider 2<br/>4 Decimals] --> H[Transformer]
    H --> I[2 Decimals<br/>Rounded UP]
```

## Prerequisites

- Java 21+
- Maven 3.9+
- **Container Runtime** (required for Quarkus Dev Services)
  - Recommended: [Podman Desktop](https://podman-desktop.io/)
  - Alternative: Docker Desktop

Quarkus Dev Services automatically provisions containers during development:
- **phone-owner-provider**: MongoDB + Keycloak (OIDC)
- **phone-charge-provider**: PostgreSQL

## Running Locally

### 1. Start phone-owner-provider (REST + MongoDB + Keycloak)

```bash
cd phone-owner-provider
./mvnw clean quarkus:dev -DskipTests -Ddebug=false
```

**Port:** `8091`

**Test:**
```bash
curl -H "Accept: application/json" http://localhost:8091/phone-owner/5511998760001
```

### 2. Start phone-charge-provider (SOAP + PostgreSQL)

```bash
cd phone-charge-provider
./mvnw clean quarkus:dev -DskipTests -Ddebug=false
```

**Port:** `8092`

**Test:**
```bash
curl -X POST http://localhost:8092/soap/phone-charge \
  -H "Content-Type: text/xml" \
  -d '<?xml version="1.0"?>
<soap:Envelope xmlns:soap="http://schemas.xmlsoap.org/soap/envelope/" 
               xmlns:ns="http://example.com/phone-charge">
  <soap:Body>
    <ns:getPhoneCharges>
      <request>
        <phoneNumber>5511998760001</phoneNumber>
        <from>2025-01-01T00:00:00</from>
        <to>2025-12-31T23:59:59</to>
      </request>
    </ns:getPhoneCharges>
  </soap:Body>
</soap:Envelope>'
```

### 3. Start phone-gateway (Camel Route) ⭐

```bash
cd phone-gateway
./mvnw clean quarkus:dev -DskipTests -Ddebug=false
```

**Port:** `8093`

**Test Gateway:**
```bash
curl -H "Accept: application/json" \
  "http://localhost:8093/phone-usage/5511998760001"
```

**Test with Date Filters:**
```bash
curl -H "Accept: application/json" \
  "http://localhost:8093/phone-usage/5511998760001?from=2025-11-01T00:00:00Z&to=2025-11-30T23:59:59Z"
```

**OpenAPI Specification:**
```bash
curl http://localhost:8093/camel-openapi
```

**Swagger UI (pre-configured to use Camel OpenAPI):**
```
http://localhost:8093/q/swagger-ui
```

## Gateway Flow Detail

```mermaid
sequenceDiagram
    participant Client
    participant Gateway
    participant Owner as phone-owner-provider
    participant Charge as phone-charge-provider
    
    Client->>Gateway: GET /phone-usage/5511998760001
    
    par Parallel Calls
        Gateway->>Owner: GET /phone-owner/5511998760001
        Gateway->>Charge: SOAP getPhoneCharges
    end
    
    Owner-->>Gateway: JSON (firstName, middleName, lastName, street, number...)
    Charge-->>Gateway: XML (calls with 4 decimal cost)
    
    Note over Gateway: Message Translator:<br/>Unify name & address<br/>Convert XML to JSON<br/>Round decimals 4→2 UP
    
    Gateway->>Gateway: Aggregate Results
    
    Gateway-->>Client: Canonical JSON
```

## Native Build

### Build Native Executable

**With GraalVM installed locally:**
```bash
cd phone-gateway
./mvnw clean package -Pnative -DskipTests
```

**Using container image (no local GraalVM required):**
```bash
cd phone-gateway
./mvnw clean package -Pnative -DskipTests \
  -Dquarkus.native.container-build=true
```

### Build Native Container Image

```bash
cd phone-gateway
podman build -f src/main/docker/Dockerfile.native-micro \
  -t phone-gateway:native .
```

### Run Native Container

```bash
podman run -i --rm \
  -p 8093:8093 \
  --memory=64m \
  -e PHONE_OWNER_URL=http://host.containers.internal:8091/phone-owner \
  -e PHONE_CHARGE_URL=http://host.containers.internal:8092/soap/phone-charge \
  phone-gateway:native
```

**Test:**
```bash
curl -H "Accept: application/json" \
  "http://localhost:8093/phone-usage/5511998760001"
```

## Project Structure

```
camel-service-gateway/
├── phone-owner-provider/    # REST/JSON provider (OIDC + MongoDB)
├── phone-charge-provider/   # SOAP/XML provider (PostgreSQL)
└── phone-gateway/          # Camel integration route (main project)
```

## Key Transformations

| Source | Transformation | Target |
|--------|---------------|--------|
| `firstName`, `middleName`, `lastName` | Concatenate | `fullName` |
| `street`, `number`, `postalCode` | Concatenate | `address` |
| XML cost (4 decimals) | Convert to JSON + Round UP | JSON cost (2 decimals) |

## Learning Outcomes

- Apache Camel REST DSL with `platform-http`
- Multicast pattern with parallel processing
- Custom aggregation strategies
- Message transformation between formats (XML↔JSON)
- SOAP integration with Camel
- Quarkus Dev Services for zero-config development
- OpenAPI documentation generation
- Native image compilation with GraalVM

