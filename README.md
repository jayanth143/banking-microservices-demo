# Banking Microservices Demo

A realistic multi-service banking system built to demonstrate the **[Code Intelligence Platform](../code-intelligence-platform)** — a Java tool that scans microservice repositories and answers natural-language questions about APIs, database schemas, validation rules, and cross-service impact.

---

## Architecture

```
┌──────────────────────────────────────────────────────────────────────────────────┐
│                        Banking Microservices Demo                                │
│                                                                                  │
│  ┌──────────────────┐  ┌──────────────────┐  ┌──────────────────┐               │
│  │  customer-service│  │   loan-service   │  │ payment-service  │               │
│  │    :8082         │  │     :8081        │  │     :8083        │               │
│  │                  │  │                  │  │                  │               │
│  │ JPA + MyBatis    │  │ JPA + Liquibase  │  │ JPA + Liquibase  │               │
│  │ SQL DDL          │  │ JdbcTemplate     │  │ Camel Java DSL   │               │
│  │                  │  │                  │  │ RestClient       │               │
│  │ [H2: customerdb] │  │ [H2: loandb]     │  │ [H2: paymentdb]  │               │
│  └────────┬─────────┘  └──────────────────┘  └────────┬─────────┘               │
│           │  GET /api/v1/customers/{id}                │                         │
│           │◀──────────────────────────────────────────┤                         │
│           │  GET /api/v1/accounts/number/{no}          │                         │
│  ┌────────▼─────────┐                         ┌───────▼──────────┐              │
│  │   kyc-service    │                         │  account-service │              │
│  │     :8084        │                         │     :8085        │              │
│  │                  │                         │                  │              │
│  │ JPA + MyBatis    │                         │ JdbcTemplate     │              │
│  │ Liquibase XML    │                         │ Apache Camel XML │              │
│  │                  │                         │ SQL DDL          │              │
│  │ [H2: kycdb]      │                         │ [H2: accountdb]  │              │
│  └──────────────────┘                         └──────────────────┘              │
│                                                                                  │
│  payment-service validates before every payment:                                │
│    1. customer-service  → KYC must be VERIFIED                                  │
│    2. account-service   → account must exist, belong to customer,               │
│                           be ACTIVE, and have sufficient balance                 │
└──────────────────────────────────────────────────────────────────────────────────┘
                                      │
                            reads local filesystem
                            (or GitHub / Bitbucket)
                                      │
                                      ▼
┌──────────────────────────────────────────────────────────────────────────────────┐
│                     Code Intelligence Platform  :8080                            │
│                                                                                  │
│  ┌─────────────┐   ┌──────────────────────────┐   ┌────────────────────────┐   │
│  │  10 Analyzers│   │   In-Memory Graph DB      │   │     Query Engine       │   │
│  │             │   │  (Apache TinkerGraph)      │   │                        │   │
│  │ Java / JPA  │──▶│                           │──▶│  40+ intents           │   │
│  │ JdbcTemplate│   │  SERVICE ──EXPOSES──▶ API │   │  Semantic (MiniLM)     │   │
│  │ Camel XML   │   │  API ──ACCESSES──▶ TABLE  │   │  OpenNLP MaxEnt        │   │
│  │ Camel Java  │   │  TABLE ──HAS_COLUMN──▶ COL│   │  Regex pre-checks      │   │
│  │ Liquibase   │   │  SERVICE ──CALLS──▶ SERVICE   │  LLM fallback (Jlama)  │   │
│  │ SQL DDL     │   │  SERVICE ──HAS_RULE──▶ RULE   └────────────────────────┘   │
│  │ MyBatis     │   │  (domain tag per SERVICE) │                                 │
│  │ Swagger     │   └──────────────────────────┘                                 │
│  │ Inter-svc   │                                                                 │
│  │ Messaging   │   ┌──────────────────────────────────────────────────────────┐ │
│  └─────────────┘   │  Chat UI  →  http://localhost:8080                       │ │
│                    └──────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────────────────────┘
```

---

## Service Summary

| Service | Port | Stack | Database | Purpose |
|---|---|---|---|---|
| **loan-service** | 8081 | JPA + Liquibase + JdbcTemplate | H2 `loandb` | Loan application lifecycle |
| **customer-service** | 8082 | JPA + MyBatis XML + SQL DDL | H2 `customerdb` | Customer profiles & KYC status |
| **payment-service** | 8083 | JPA + Camel Java DSL + Liquibase + RestClient | H2 `paymentdb` | NEFT/RTGS/IMPS/UPI payments with cross-service validation |
| **kyc-service** | 8084 | JPA + MyBatis + Liquibase | H2 `kycdb` | KYC verification & risk rating |
| **account-service** | 8085 | JdbcTemplate + Camel XML + SQL DDL | H2 `accountdb` | Account management & transactions |
| **code-intelligence-platform** | 8080 | Spring Boot + TinkerGraph + Jlama | CSV | Indexes all services; chat interface |

---

## Payment Validation Flow

payment-service enforces the following checks before processing any payment request:

```
POST /api/v1/payments/initiate
        │
        ▼
1. GET customer-service :8082 /api/v1/customers/{customerId}
   └─ 404 → 400 "Customer not found"
   └─ KYC ≠ VERIFIED → 422 "Payment blocked: customer KYC not verified"
        │
        ▼
2. GET account-service :8085 /api/v1/accounts/number/{senderAccount}
   └─ 404 → 400 "Sender account not found"
   └─ account.customerId ≠ request.customerId → 400 "Account does not belong to customer"
   └─ status ≠ ACTIVE → 422 "Sender account is not active"
   └─ balance < amount → 422 "Insufficient balance"
        │
        ▼
3. Persist payment + publish to Camel route
```

Both client classes (`CustomerServiceClient`, `AccountServiceClient`) use Spring Boot 3.2's `RestClient` with base URLs configured via `${services.customer.url}` and `${services.account.url}` in `application.yml`.

---

## Sequence Diagrams

### 1 — Indexing Flow (CIP scans the microservices)

```
Developer          CIP :8080          Local Filesystem       Graph DB (TinkerGraph)
    │                  │                      │                        │
    │  POST /api/      │                      │                        │
    │  index/run       │                      │                        │
    │─────────────────▶│                      │                        │
    │                  │  read files          │                        │
    │                  │─────────────────────▶│                        │
    │                  │  *.java, *.xml,       │                        │
    │                  │  *.sql, *.yml         │                        │
    │                  │◀─────────────────────│                        │
    │                  │                      │                        │
    │                  │  [10 analyzers run in parallel]               │
    │                  │  JavaCodeAnalyzer ─── APIs, validations        │
    │                  │  JpaEntityAnalyzer ── Tables, columns          │
    │                  │  JdbcTemplateAnalyzer SQL → table names        │
    │                  │  CamelXmlAnalyzer ─── XML route SQL            │
    │                  │  LiquibaseAnalyzer ── DDL changesets           │
    │                  │  MyBatisAnalyzer ──── mapper queries           │
    │                  │  InterServiceAnalyzer RestClient/Feign calls   │
    │                  │  MessagingAnalyzer ─── Kafka/RabbitMQ queues   │
    │                  │  SwaggerChecker ────── @Operation compliance   │
    │                  │                      │                        │
    │                  │  build graph ─────────────────────────────────▶│
    │                  │  SERVICE/API/TABLE vertices                    │
    │                  │  CALLS edges (payment→customer, payment→account│
    │                  │  HAS_RULE edges + BUSINESS_RULE vertices       │
    │                  │  domain tag on each SERVICE vertex             │
    │                  │◀─────────────────────────────────────────────│
    │  IndexStats      │                      │                        │
    │◀─────────────────│                      │                        │
```

### 2 — Payment Request with Cross-Service Validation

```
Client        payment-service :8083    customer-service :8082   account-service :8085
  │                  │                         │                        │
  │  POST            │                         │                        │
  │  /payments/      │                         │                        │
  │  initiate        │                         │                        │
  │─────────────────▶│                         │                        │
  │                  │  GET /customers/{id}    │                        │
  │                  │────────────────────────▶│                        │
  │                  │  {kycStatus: "VERIFIED"}│                        │
  │                  │◀────────────────────────│                        │
  │                  │  GET /accounts/number/  │                        │
  │                  │  {accountNo}            │                        │
  │                  │─────────────────────────────────────────────────▶│
  │                  │  {status:"ACTIVE",       │                        │
  │                  │   balance: 50000.00}     │                        │
  │                  │◀─────────────────────────────────────────────────│
  │                  │                         │                        │
  │                  │  [all checks pass]       │                        │
  │                  │  persist payment         │                        │
  │  201 Created     │                         │                        │
  │◀─────────────────│                         │                        │
```

### 3 — Query Flow (natural-language chat)

```
User              CIP Chat UI            Intent Detector          Graph / LLM
  │                    │                       │                       │
  │  "which services   │                       │                       │
  │  does payment-     │                       │                       │
  │  service call?"    │                       │                       │
  │───────────────────▶│                       │                       │
  │                    │  POST /api/chat       │                       │
  │                    │──────────────────────▶│                       │
  │                    │  [5-layer detection]  │                       │
  │                    │  Regex → ServiceCallGraph                     │
  │                    │                       │                       │
  │                    │  graph traverse ──────────────────────────────▶│
  │                    │  SERVICE("payment-service")                   │
  │                    │  .out(CALLS) → customer-service, account-svc  │
  │                    │◀──────────────────────────────────────────────│
  │  "payment-service  │                       │                       │
  │   calls 2 services"│                       │                       │
  │◀───────────────────│                       │                       │
```

---

## Prerequisites

| Tool | Version | Check |
|---|---|---|
| Java JDK | 21 LTS | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Git | any | `git --version` |

No Docker. No cloud services. All databases are embedded H2 (in-memory with `DB_CLOSE_DELAY=-1`).

---

## Setup — Step by Step

### Step 1 — Clone both repositories

```bash
git clone https://github.com/jayanth143/banking-microservices-demo.git
git clone https://github.com/jayanth143/code-intelligence-platform.git
```

### Step 2 — Point the CIP at the demo services

Edit `code-intelligence-platform/src/main/resources/application.yml`:

```yaml
providers:
  local:
    enabled: true
    base-dir: /path/to/banking-microservices-demo   # ← absolute path to this repo
    repos: account-service,payment-service,customer-service,loan-service,kyc-service
```

---

## Starting All Services

### Option A — Start everything with one script

Save the following as `start-all.sh` in the `banking-microservices-demo/` root:

```bash
#!/bin/bash
set -e
BASE="$(cd "$(dirname "$0")" && pwd)"

echo "Starting banking microservices..."

start_service() {
  local name=$1 dir=$2 port=$3
  if lsof -ti :$port >/dev/null 2>&1; then
    echo "  ⚠  $name already running on :$port"
    return
  fi
  (cd "$dir" && mvn spring-boot:run -q > "/tmp/${name}.log" 2>&1) &
  echo "  ▶  $name :$port  (log: /tmp/${name}.log)"
}

start_service loan-service     "$BASE/loan-service"     8081
start_service customer-service "$BASE/customer-service" 8082
start_service payment-service  "$BASE/payment-service"  8083
start_service kyc-service      "$BASE/kyc-service"      8084
start_service account-service  "$BASE/account-service"  8085

echo ""
echo "Waiting for services to be ready..."
for port in 8081 8082 8083 8084 8085; do
  until curl -s "http://localhost:$port/swagger-ui.html" -o /dev/null -w "%{http_code}" 2>/dev/null | grep -q "302\|200"; do
    sleep 2
  done
  echo "  ✓  :$port ready"
done

echo ""
echo "All services are up. Now start the Code Intelligence Platform:"
echo "  cd ../code-intelligence-platform && mvn spring-boot:run"
echo "  Then open: http://localhost:8080"
```

```bash
chmod +x start-all.sh
./start-all.sh
```

### Option B — Start each service individually

```bash
# Terminal 1
cd banking-microservices-demo/loan-service && mvn spring-boot:run

# Terminal 2
cd banking-microservices-demo/customer-service && mvn spring-boot:run

# Terminal 3
cd banking-microservices-demo/payment-service && mvn spring-boot:run

# Terminal 4
cd banking-microservices-demo/kyc-service && mvn spring-boot:run

# Terminal 5
cd banking-microservices-demo/account-service && mvn spring-boot:run
```

### Step 3 — Start the Code Intelligence Platform

```bash
# Terminal 6
cd code-intelligence-platform
mvn spring-boot:run
```

CIP starts on **:8080** and immediately indexes the demo services on startup.

To trigger a manual re-index at any time:

```bash
curl -X POST http://localhost:8080/api/index/run
```

---

## Service URLs

| Service | Swagger UI | H2 Console | JDBC URL |
|---|---|---|---|
| loan-service | http://localhost:8081/swagger-ui.html | http://localhost:8081/h2-console | `jdbc:h2:mem:loandb` |
| customer-service | http://localhost:8082/swagger-ui.html | http://localhost:8082/h2-console | `jdbc:h2:mem:customerdb` |
| payment-service | http://localhost:8083/swagger-ui.html | http://localhost:8083/h2-console | `jdbc:h2:mem:paymentdb` |
| kyc-service | http://localhost:8084/swagger-ui.html | http://localhost:8084/h2-console | `jdbc:h2:mem:kycdb` |
| account-service | http://localhost:8085/swagger-ui.html | http://localhost:8085/h2-console | `jdbc:h2:mem:accountdb` |
| **CIP (Chat UI)** | **http://localhost:8080** | — | — |

> **H2 Console login**: Username `sa`, Password *(blank)*, use the JDBC URL above.

---

## What CIP Discovers

### API Inventory
All REST endpoints across every service — HTTP method, path, controller method, file + line.

### Validation Rules
`@NotNull`, `@Pattern`, `@DecimalMin`, `@Size`, `@Email`, etc. per endpoint, including validations declared on DTO request bodies.

### Database Schemas
Tables + columns from JPA `@Entity` annotations, Liquibase XML changesets, and raw SQL DDL files. Primary keys and indexes included.

### SQL Usage
- **Static SQL** (JdbcTemplate): table names extracted per endpoint
- **Dynamic SQL**: flagged at the file:line for manual review
- **MyBatis XML**: full query → table/column mapping
- **Apache Camel routes**: SQL URIs in both Java DSL and XML routes

### Inter-Service Calls
payment-service makes HTTP calls to customer-service and account-service using Spring Boot 3.2 `RestClient`. CIP's `InterServiceCallAnalyzer` detects the `@Value("${services.X.url}")` pattern in constructor parameters and creates `CALLS` edges in the graph.

```
payment-service ──CALLS──▶ customer-service  (RestClient, CustomerServiceClient)
payment-service ──CALLS──▶ account-service   (RestClient, AccountServiceClient)
```

### LLM-Enriched Graph (after each index)
After graph population, CIP's `LlmGraphEnricher` adds:
- **Domain tag** on each SERVICE vertex: `Payment Processing`, `Account Management`, `Customer KYC`, etc.
- **BUSINESS_RULE vertices** connected via `HAS_RULE` edges, expressing the validation logic in plain English

Query these with: `"show business rules for payment-service"` or `"what domain is account-service?"`

### Cross-Service Relationships
```
CUSTOMERS   ← customer-service (owns)
            + loan-service      (JOIN in service layer)
            + kyc-service       (UPDATE via MyBatis)

ACCOUNTS    ← account-service  (owns — JdbcTemplate)
            + payment-service   (Camel reconciliation route)

PAYMENTS    ← payment-service  (owns — JPA)
            + kyc-service       (MyBatis — PAN lookup)

LOAN_APPLICATIONS ← loan-service  (owns — JPA)
                  + kyc-service    (MyBatis — fraud signal)

KYC_RECORDS ← kyc-service        (owns — JPA + Liquibase)
```

### Swagger Compliance
Endpoints missing `@Operation`, `@ApiResponse`, `@Parameter`, or `@Schema` are surfaced as violations.

---

## Sample Questions for the CIP Chat

```
# API inventory
how many APIs do we have across all services?
show me all APIs in account-service
list POST endpoints in loan-service

# Database
show schema of ACCOUNTS table
which table has column PAN_NUMBER?
primary keys of LOAN_APPLICATIONS

# Validation
which APIs validate PAN number?
show APIs with no input validations
which APIs use @NotNull on the amount field?

# Impact analysis
impact of changing CUSTOMERS.PAN_NUMBER column
impact of dropping the LOAN_APPLICATIONS table
if I rename field panNumber to panCode, which APIs are affected?

# Cross-service calls
which services does payment-service call?
any API calls to other services?
who calls account-service?
show inter-service dependencies

# Business rules & domain
show business rules for payment-service
what domain is account-service?
what business rules does customer-service enforce?

# Messaging
who publishes to the payment queue?
show queues in payment-service

# Swagger compliance
show swagger issues in loan-service
which APIs are missing @Operation documentation?

# Service overview
what does account-service do?
give me a summary of payment-service
which service has the most APIs?
show services ranked by API count
```

---

## Intentional Design Choices (for CIP Testing)

| Design Choice | Which Service | Why |
|---|---|---|
| Missing `@Operation` on some endpoints | customer-service, kyc-service | Tests swagger compliance detection |
| Dynamic SQL with `StringBuilder` | account-service (`searchAccounts`) | Flagged by JdbcTemplateAnalyzer |
| Two Camel DSL styles | payment-service (Java), account-service (XML) | Tests both analyzer types |
| Mixed schema sources | All services | Tests JPA + Liquibase + DDL + MyBatis all together |
| PEP / AML business rules in service layer | account-service | Tests ServiceImplValidations intent |
| RestClient + @Value inter-service calls | payment-service | Tests RestClient builder detection in InterServiceCallAnalyzer |
| Cross-service validation chain | payment-service → customer/account | Tests ServiceCallGraph intent + CALLS graph edges |

---

## Project Structure

```
banking-microservices-demo/
├── account-service/          JdbcTemplate + Apache Camel XML routes + SQL DDL
│   ├── src/main/java/        AccountController, AccountService
│   │   └── controller/       GlobalExceptionHandler (404/400/500)
│   ├── src/main/resources/
│   │   ├── camel/            account-routes.xml (Camel XML routes with SQL)
│   │   └── db/               V1__create_account_tables.sql
│   └── pom.xml
├── customer-service/         JPA + MyBatis XML + SQL DDL
│   ├── src/main/java/        CustomerController, CustomerService, CustomerMapper
│   │   └── controller/       GlobalExceptionHandler (404/400/500)
│   ├── src/main/resources/
│   │   ├── db/               V1__create_customer_tables.sql
│   │   └── mapper/           CustomerMapper.xml (MyBatis)
│   └── pom.xml
├── kyc-service/              JPA + MyBatis + Liquibase XML
│   ├── src/main/java/        KycController, KycService
│   ├── src/main/resources/
│   │   ├── db/changelog/     V1__create_kyc_tables.xml (Liquibase)
│   │   └── KycMapper.xml     (MyBatis referencing LOAN_APPLICATIONS + PAYMENTS)
│   └── pom.xml
├── loan-service/             JPA + Liquibase + JdbcTemplate (static + dynamic SQL)
│   ├── src/main/java/        LoanController, LoanService
│   │   └── controller/       GlobalExceptionHandler (404/400/500)
│   ├── src/main/resources/
│   │   └── db/changelog/     V1__create_loan_tables.xml (Liquibase)
│   └── pom.xml
├── payment-service/          JPA + Apache Camel Java DSL + Liquibase + RestClient
│   ├── src/main/java/
│   │   ├── client/           CustomerServiceClient, AccountServiceClient
│   │   │   └── dto/          CustomerResponse, AccountResponse
│   │   ├── controller/       PaymentController, GlobalExceptionHandler
│   │   ├── service/          PaymentService (cross-service validation)
│   │   └── routes/           PaymentRoutes (Camel Java DSL)
│   ├── src/main/resources/
│   │   ├── application.yml   services.customer.url, services.account.url
│   │   └── db/changelog/     V1__create_payment_tables.xml (Liquibase)
│   └── pom.xml
├── start-all.sh              Convenience script to start all 5 services
└── README.md
```

---

## Troubleshooting

**Port already in use**

```bash
lsof -ti :8081 | xargs kill -9   # replace port as needed
```

**customer-service fails to start — `Table 'CUSTOMERS' not found`**

Ensure `spring.sql.init.mode: always` and the schema file path is correct in `application.yml`.

**account-service Camel XML route not loading**

The `camel-xml-io-dsl` dependency must be present in `pom.xml`. Do **not** use `camel-spring-xml-starter` (does not exist in Maven Central).

**CIP shows 0 APIs after indexing**

Verify `providers.local.base-dir` in `application.yml` points to the absolute path of this directory and the service folder names match the `repos:` list exactly.

**H2 console shows empty tables**

H2 in-memory databases are initialised on service start. They are empty until you call the service APIs. Use Swagger UI to create test data.

**payment-service returns 422 on valid payment**

Ensure customer-service (:8082) and account-service (:8085) are running and the customer's KYC status is `VERIFIED` and the account is `ACTIVE` with sufficient balance.

**CIP shows "No inter-service calls detected"**

Re-index after payment-service is in the scanned repos list. The RestClient detection requires a constructor with `@Value("${services.X.url}")` — payment-service uses this exact pattern.
