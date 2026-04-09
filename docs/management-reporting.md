# Management Reporting Guide

Use the generated Gatling HTML report as the primary artifact for management reviews.

## Where The Report Is

Each execution creates a report under:

```text
build/reports/gatling/<run-folder>/index.html
```

## Graphs To Include In Reviews

Use these graphs from the Gatling report:

1. Active users over time
2. Requests per second over time
3. Response time percentiles over time
4. Response time distribution
5. Request success versus failure count
6. Error summary by reason

## Metrics To Highlight

Include these values in the summary slide or email:

- Scenario name
- Environment
- Load profile
- Virtual users
- Test duration
- Total requests
- Success rate
- Failure rate
- Average throughput
- Min response time
- Mean response time
- Max response time
- p95 response time
- p99 response time
- Top error reason

## Suggested Management Summary Format

```text
Scenario: Small request API check
Environment: dev
Profile: fixed
Users: 5
Duration: 10 seconds
Total requests: 50
Success rate: 100%
Failure rate: 0%
Mean throughput: 4.17 requests/second
Mean response time: 23 ms
p95 response time: 48 ms
p99 response time: 280 ms
Top error: None
```

## Recommendation

Use the Gatling HTML report for charts and a short summary like the above for management. This keeps the output visual, detailed, and easy to circulate.
