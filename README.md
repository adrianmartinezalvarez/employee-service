# Employee directory API

A local Spring Boot service for adding fictional employees and reading the resulting directory. Use it to follow a JSON request from validation through JPA persistence and back to the client. The directory starts empty and resets on restart.

## Five-minute demo

Use JDK 21, Maven 3.9+ and curl. Run the service from the repository root.

```sh
mvn verify
java -jar target/employee-data-service-0.0.1-SNAPSHOT.jar
```

In another terminal, create a fictional record and list the result.

```sh
base=http://127.0.0.1:8070
curl -fsS "$base/all"
curl -isS -H 'Content-Type: application/json' \
  -d '{"name":"  Alex Example  ","role":"Designer"}' "$base/add"
curl -fsS "$base/all"
```

Expect an empty array first, then HTTP 200 with an empty body, then an array containing a generated numeric ID, `Alex Example` and `Designer`. Stop with Ctrl+C. If the port is taken, append `--server.port=8071` to the Java command and update the base URL.

## Contract

| Method and route | Input | Expected result |
| --- | --- | --- |
| `GET /all` | None | HTTP 200 with a JSON array ordered by ID |
| `POST /add` | JSON containing only `name` and `role` | HTTP 200, no body |
| `POST /add` | Blank fields, unknown fields including `id`, or malformed JSON | HTTP 400, no write |
| `POST /all` | Any | HTTP 405 |

Both fields are required, single-line text of at most 100 UTF-16 code units before trimming. The server strips leading and trailing whitespace. A role is a job title and confers no application permissions. Repeating a valid POST creates a second row.

## Architecture and boundaries

- [CreateEmployee](src/main/java/com/employee/CreateEmployee.java) defines the accepted fields. The [controller](src/main/java/com/employee/EmployeeController.java) validates the request and constructs a new entity without a client-supplied key.
- [EmployeeRepository](src/main/java/com/employee/EmployeeRepository.java) stores records in an in-memory H2 database. The mapped role column is `job_role`. An external database would need a schema migration.
- The listener defaults to loopback and the H2 console is disabled. There is no authentication, pagination or retention policy. Keep this demo local and use invented data only.

## Tests and maintenance

Run `mvn test` to check [normalization and limits](src/test/java/com/employee/CreateEmployeeTest.java) and the [HTTP and database contract](src/test/java/com/employee/EmployeeDataServiceApplicationTests.java). The integration tests run in transactions that roll back after each case. Run `mvn verify` for the executable jar and PMD checks across application and test code.

[GitHub Actions](.github/workflows/monthly-security.yml) checks pull requests and pushes to `master` with actionlint and Maven on Java 21. The monthly workflow also scans history, source and dependencies. The application uses the Spring Boot 4.2.1 platform and Jakarta APIs. To troubleshoot a compiler mismatch, compare `mvn -v` and `java -version`.

## Check the packaged libraries

After a clean build, run `bash scripts/check-runtime.sh target` with Trivy 0.77.0 and jq installed. The [script](scripts/check-runtime.sh) copies one executable JAR to a temporary directory and checks its nested Spring Boot libraries. It fails on an incomplete scan, missing package evidence or any fixable high or critical finding. If several versions are present, clean the output and build again.

CI verifies the scanner download against its SHA-256 digest and runs the same check after the tests. Only counts are printed. A successful run covers recognized packages in the executable at scan time. Test tools and build plugins are outside this artifact check.
