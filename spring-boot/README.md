# ePortfolio API (Spring Boot)

REST version of ePortfolio. Needs Java 17+ and Maven.

    mvn test
    mvn spring-boot:run

| Method | Path | Body / query |
|---|---|---|
| GET | /api/investments | symbol, keywords, min, max (all optional) |
| POST | /api/investments | symbol, name, type (STOCK or MUTUAL_FUND), quantity, price |
| POST | /api/investments/{symbol}/sell | quantity, price |
| PUT | /api/investments/{symbol}/price | price |
| GET | /api/gain | |

Differences from the Swing app: data is saved, symbols match exactly, search filters combine,
and gain is split into realized (past sales) and unrealized (if sold now, after fees).
There is no login, so run it locally only.
