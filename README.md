# Gatling API Performance Framework

This project is a Gradle-based Gatling framework for API performance testing. It uses the public JSONPlaceholder API as a sample target and supports parameterized environments and load profiles.

## Features

- Parameterized environment selection with `env` and optional `baseUrl` override
- Configurable load profiles: `fixed`, `ramp-up`, `spike`, `peak`
- Configurable virtual users with `users`
- Configurable duration with `durationSeconds`
- Reusable configuration and injection-profile helpers
- Reusable user journeys for common API methods: `GET`, `POST`, `PUT`, `PATCH`, `DELETE`
- Scenario structure based on user journeys instead of isolated single requests

## Project Structure

- `src/test/java/com/karthee/performance/config`: environment and runtime parameter handling
- `src/test/java/com/karthee/performance/core`: load-profile generation
- `src/test/java/com/karthee/performance/journeys`: reusable API user journeys
- `src/test/java/com/karthee/performance/simulations`: Gatling simulations
- `src/test/resources/environments.properties`: environment-specific base URLs

## Environment Configuration

Edit `src/test/resources/environments.properties` to point each environment at the right base URL:

```properties
dev.baseUrl=https://jsonplaceholder.typicode.com
qa.baseUrl=https://jsonplaceholder.typicode.com
prod.baseUrl=https://jsonplaceholder.typicode.com
```

You can also override the URL at runtime with `-DbaseUrl=...`.

## Running the Test

This repository is configured for Gradle. If Gradle is not installed locally, use the Gradle wrapper once it has been generated in the project.

## Profile Commands

Smoke test uses the lightweight single-request simulation:

```bash
./gradlew smokeTest
```

Ramp-up profile:

```bash
./gradlew rampTest
```

Spike profile:

```bash
./gradlew spikeTest
```

Peak profile:

```bash
./gradlew peakTest
```

## Example Commands

Smoke test with defaults:

```bash
./gradlew smokeTest
```

Smoke test with custom environment and duration:

```bash
./gradlew smokeTest -Denv=qa -DdurationSeconds=15
```

Ramp-up with custom users and duration:

```bash
./gradlew rampTest -Denv=qa -Dusers=50 -DdurationSeconds=180
```

Spike with higher load:

```bash
./gradlew spikeTest -Denv=prod -Dusers=100 -DdurationSeconds=120
```

Peak with a controlled rise and fall:

```bash
./gradlew peakTest -Denv=prod -Dusers=80 -DdurationSeconds=240
```

Direct Gatling execution without the named wrappers:

```bash
./gradlew gatlingRun --non-interactive \
  --simulation com.karthee.performance.simulations.JsonPlaceholderSimulation \
  -Denv=dev \
  -DloadProfile=fixed \
  -Dusers=20 \
  -DdurationSeconds=120
```

## Load Profile Semantics

- `fixed`: keeps the requested number of concurrent users constant for the whole test
- `ramp-up`: ramps from 1 user to the requested number of concurrent users during the whole test
- `spike`: stays quiet first, then surges quickly to the requested number of users and holds
- `peak`: ramps up, sustains the peak, then ramps back down

## Reusing This Framework For Your APIs

You can use this framework for your own APIs, but not by magic for every endpoint without configuration. Any real API still needs:

- Base URL and environment details
- Endpoint paths
- Request payloads
- Authentication headers or tokens
- Response validations
- Business user journeys

This framework now gives you the reusable structure for the common request types:

- `GET`
- `POST`
- `PUT`
- `PATCH`
- `DELETE`

The current sample journey in [ApiJourneys.java](/Users/karthee/IdeaProjects/gatling-api-performance-test/src/test/java/com/karthee/performance/journeys/ApiJourneys.java) shows a realistic user flow:

1. Read list data
2. Open one record
3. Read related child data
4. Create a new resource
5. Update the resource
6. Patch the resource
7. Delete the resource

To adapt this framework for your API:

1. Replace the sample endpoints in `ApiJourneys`
2. Add auth headers or token handling in `HttpProtocolFactory`
3. Add your request bodies and business checks
4. Create separate journeys for each business flow such as login, search, checkout, booking, or order tracking

Example journey ideas:

- Login -> fetch profile -> update preferences -> logout
- Search products -> view product -> add to cart -> checkout
- Create order -> get order -> amend order -> cancel order
- Upload document -> verify status -> download processed result

## Reports And Graphs

Gatling already generates a full HTML report with multiple interactive graphs after every execution. This is the closest equivalent to the Postman/Newman visual report, but with deeper performance metrics.

Generated report location:

```bash
build/reports/gatling/<run-folder>/index.html
```

Example generated reports:

```bash
build/reports/gatling/smallrequestsimulation-20260409100133372/index.html
build/reports/gatling/smallrequestsimulation-20260409093710636/index.html
```

Management-ready graphs available in the Gatling HTML report:

- Requests per second over time
- Response time percentiles over time
- Active users over time
- Response time distribution
- Number of requests by status: OK vs KO
- Errors table with failure reasons
- Per-request performance graphs
- Min, max, mean, standard deviation, and percentile metrics

Recommended metrics to review with management:

- Total request count
- Success and failure percentages
- Throughput in requests per second
- Min, max, mean, p50, p75, p95, and p99 response times
- Error distribution and root-cause messages
- Active users versus response time correlation

For presentation, open the latest `index.html` report and use the global charts plus the per-request chart page for the most important API calls.

## Notes

- JSONPlaceholder is a public fake REST API intended for demos and testing: https://jsonplaceholder.typicode.com/guide
- Gatling dependency versions were aligned with current Gatling Gradle coordinates:
  - Gatling `3.15.0`
  - Gradle plugin `io.gatling.gradle`
