# Banking Microservices Demo

A realistic multi-service banking system designed to test the [Code Intelligence Platform](https://github.com/jayanth143/code-intelligence-platform) — a Java-based tool that scans microservice repositories and answers natural-language questions about APIs, database schemas, validation rules, and cross-service impact.

## Services

| Service | Port | Key Tech | Purpose |
|---|---|---|---|
| **loan-service** | 8082 | JPA + Liquibase XML + JdbcTemplate | Loan application lifecycle |
| **payment-service** | 8083 | JPA + Apache Camel Java DSL + Liquibase XML | NEFT/RTGS/IMPS/UPI payments |
| **customer-service** | 8081 | JPA + MyBatis XML + SQL DDL | Customer profiles & KYC status |
| **kyc-service** | 8084 | JPA + MyBatis XML + Liquibase XML | KYC verification & risk rating |
| **account-service** | 8085 | JdbcTemplate + Apache Camel XML + SQL DDL | Account management & transactions |

## What the Platform Can Discover

- **API Inventory**: All REST endpoints across every service
- **Validation Rules**: `@NotNull`, `@Pattern`, `@DecimalMin`, `@Size`, etc. per endpoint
- **Database Schemas**: Tables + columns from JPA entities, Liquibase changesets, and raw SQL DDL
- **SQL Usage**: Static SQL (JdbcTemplate), dynamic SQL (flagged), MyBatis XML queries, Camel routes
- **Cross-Service Relationships**: e.g. CUSTOMERS table referenced in 4 out of 5 services
- **Swagger Compliance**: Endpoints missing `@Operation`, `@ApiResponse`, or `@Parameter` docs

## Cross-Service Table References

```
CUSTOMERS   ← customer-service (owns) + loan-service JOIN + kyc-service UPDATE + payment-service Camel + account-service JOIN
ACCOUNTS    ← account-service (owns) + payment-service Camel reconciliation + loan-service JdbcTemplate
PAYMENTS    ← payment-service (owns) + kyc-service MyBatis + account-service Camel fraud detection
LOAN_APPLICATIONS ← loan-service (owns) + kyc-service MyBatis (fraud signal)
KYC_RECORDS ← kyc-service (owns) + payment-service high-value check (PAN lookup)
```

## Sample Questions for the Platform

```
How many endpoints are available across all services?
Which endpoints use @NotNull validation on the amount field?
Which APIs query the CUSTOMERS table?
What is the impact if CUSTOMERS.PAN_NUMBER column is renamed?
Which endpoints are missing Swagger @Operation documentation?
Which services join PAYMENTS with ACCOUNTS?
How many endpoints validate IFSC codes?
Which MyBatis queries reference LOAN_APPLICATIONS?
What tables do the Camel routes in account-service use?
```

## Running Locally

Each service runs independently with an embedded H2 database.

### Prerequisites

- Java 21
- Maven 3.9+

### Start a service

```bash
cd loan-service
mvn spring-boot:run
```

### Swagger UI

Each service exposes Swagger UI at `http://localhost:{port}/swagger-ui.html`

| Service | Swagger URL |
|---|---|
| customer-service | http://localhost:8081/swagger-ui.html |
| loan-service | http://localhost:8082/swagger-ui.html |
| payment-service | http://localhost:8083/swagger-ui.html |
| kyc-service | http://localhost:8084/swagger-ui.html |
| account-service | http://localhost:8085/swagger-ui.html |

### H2 Console

Each service exposes an H2 console at `http://localhost:{port}/h2-console`  
JDBC URL: `jdbc:h2:mem:{servicename}db` (e.g. `jdbc:h2:mem:loandb`)

## Intentional Design Choices for Testing

1. **Mixed Swagger coverage**: Some endpoints deliberately lack `@Operation`/`@ApiResponse` to test compliance checking.
2. **Mixed SQL styles**: JPA entities, raw SQL DDL, Liquibase XML, MyBatis XML, JdbcTemplate static SQL, and dynamic SQL — all present.
3. **Dynamic SQL**: Flagged for manual review; search endpoints in multiple services use dynamic query building.
4. **Cross-service joins**: MyBatis mappers and Camel routes join tables owned by other services to simulate real microservice data coupling.
5. **Apache Camel — two styles**: payment-service uses Java DSL `RouteBuilder`; account-service uses XML route definitions.

## Architecture

```
banking-microservices-demo/
├── customer-service/   # JPA + MyBatis XML + SQL DDL
├── loan-service/       # JPA + Liquibase XML + JdbcTemplate (static + dynamic)
├── payment-service/    # JPA + Camel Java DSL + Liquibase XML
├── kyc-service/        # JPA + MyBatis XML + Liquibase XML
└── account-service/    # JdbcTemplate + Camel XML routes + SQL DDL
```
