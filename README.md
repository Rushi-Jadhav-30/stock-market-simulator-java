# Stock Market Simulator (Java)

A simulated stock market and portfolio built with **Java 21 and Spring Boot 3.5**. Fictional listings move by bounded random ticks; you start with 100,000.00 simulated cash and buy or sell through a REST API. **No real market data and no real trading.**

> Portfolio project by Rushikesh Jadhav (Pune, India), a Java backend developer working with Spring Boot, Kafka and AWS.

## Architecture (clean, layered)

```mermaid
flowchart LR
    C[Client] --> API[api: MarketController<br/>validation + DTOs]
    API --> MS[application: MarketService<br/>seeded listings, ticks]
    API --> PS[application: PortfolioService<br/>buy / sell rules]
    PS --> MS
    MS --> D[domain: Stock<br/>bounded price moves]
    API --> EH[api: GlobalExceptionHandler<br/>typed JSON errors]
```

- **Domain** has no framework dependencies; `Stock` bounds every move and floors the price at 1.00.
- **Application** services own the rules: `TradingException` codes (`UNKNOWN_SYMBOL`, `INSUFFICIENT_FUNDS`, `INSUFFICIENT_SHARES`), synchronised portfolio mutations, injectable `Random` for deterministic tests.
- **API** is a thin adapter: Bean Validation on requests, DTO records out, one exception handler mapping failures to consistent JSON (`404` unknown symbol, `422` rule violation, `400` validation).
- **Logging** via SLF4J: trades and ticks at INFO, rejected orders at WARN.

## Run

```bash
mvn spring-boot:run
```

```bash
curl localhost:8080/api/stocks
curl -X POST localhost:8080/api/market/tick
curl -X POST localhost:8080/api/portfolio/buy -H 'Content-Type: application/json' -d '{"symbol":"ACME","quantity":10}'
curl -X POST localhost:8080/api/portfolio/sell -H 'Content-Type: application/json' -d '{"symbol":"ACME","quantity":4}'
curl localhost:8080/api/portfolio
```

Seeded fictional listings: `ACME` 120.00, `NOVA` 85.50, `ORBIT` 210.75, `PULSE` 42.20. Each tick moves every price by a random amount in [-3%, +3%].

## Tests and CI

`mvn verify` runs unit tests for buy/sell rules, insufficient funds/shares, unknown symbols and bounded ticks. GitHub Actions builds on every push and pull request; Dependabot keeps Maven and Actions current.

## Roadmap

- Multiple user portfolios with persistence (PostgreSQL)
- Scheduled ticks and price history
- Kafka price-tick events feeding a live dashboard
- Deploy to AWS (ECS)

## Licence

MIT — see [LICENSE](LICENSE).
