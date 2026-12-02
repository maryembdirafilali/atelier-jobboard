# Canditature microservice

The `canditature` service runs on port `8085`, registers with Eureka, and stores applications in an in-memory H2 database. It calls `CANDIDAT` and `JOB` through OpenFeign; neither service URL is configured in this service.

Start Eureka, then the `candidat` and `job` services, and finally this service. Wait for all three applications to appear in the Eureka dashboard before testing remote calls.

Open Swagger UI at `http://localhost:8085/swagger-ui.html` (or `http://localhost:8085/swagger-ui/index.html`). Expand an operation, select **Try it out**, enter its parameters or JSON body, then select **Execute**. Feign-backed operations require both `CANDIDAT` and `JOB` to be registered and running in Eureka.

## Application API

Base path: `/mic3/candidature/applications`

| Method | Path | Purpose |
|---|---|---|
| `GET` | `/` | List applications; optional `candidateId` and `jobId` query filters |
| `GET` | `/{id}` | Return an application enriched with its candidate and job |
| `POST` | `/` | Apply to an available job |
| `PUT` | `/{id}` | Update the motivation, application date, or both |
| `DELETE` | `/{id}` | Withdraw an application |

Example request:

```json
{
  "candidateId": 1,
  "jobId": 1,
  "motivation": "I am interested in this position."
}
```

`applicationDate` is optional and defaults to the current date. It cannot be in the future. A candidate and job must exist, the job must be available, and a candidate can apply to a given job only once.

The service returns `404` when a candidate, job, or application is missing; `409` for an unavailable job or duplicate application; `400` for invalid input or a future application date; `503` when a remote service is unavailable; and `502` when a remote response cannot be decoded.
