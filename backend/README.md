# Backend

Java 21+ Spring Boot application. Market data, indicators, signal logic, risk checks, persistence and paper trading will be implemented here.

## Run locally

Use JDK 21 or later and Maven 3.6.3 or later. Start the native MySQL service and load the project database credentials first. From this directory, run:

```powershell
& ..\infra\Use-LocalDatabase.ps1
mvn spring-boot:run
```

On the initial Windows development machine, Temurin 21 was installed separately from Java 17. If Maven still reports Java 17, select the installed JDK in the current PowerShell session before running Maven:

```powershell
$env:JAVA_HOME = Join-Path $env:LOCALAPPDATA 'StrikePulse\jdk\jdk-21.0.13.1+2'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -version
```

Visit `http://localhost:8080/actuator/health`. The response includes overall status and `components.db.status`. Both should be `UP` when the application and MySQL are healthy. Sensitive connection details remain hidden.

The default HTTP port is 8080. Set the `STRIKEPULSE_PORT` environment variable to a valid port to override it. Invalid port configuration prevents the application from starting.

Run the automated startup and HTTP health checks with `mvn test` after loading database credentials. Build the executable JAR with `mvn clean package`.

## Profiles and credentials

| Profile | Purpose | Required credentials |
| --- | --- | --- |
| `dev` (default) | Local backend development | Database credentials |
| `test` | Automated tests on an ephemeral port | Database credentials |
| `paper` | Paper-trading environment | Database credentials, `KITE_API_KEY`, `KITE_API_SECRET` |

The paper profile reads credentials directly from process environment variables. Supply them through a secure local environment or a secret manager that injects environment variables. `OPENAI_API_KEY` is optional until AI integration is implemented. Never paste actual credentials into repository files, command history, or application logs. Credential string representations are redacted. The only enabled Actuator endpoint is health, and its details are hidden.

After loading the database credentials and securely setting the Kite variables in the current process, select the paper profile and start the backend:

```powershell
$env:SPRING_PROFILES_ACTIVE = 'paper'
mvn spring-boot:run
```

Missing or blank Kite credentials cause startup to fail with the missing variable name. For normal local development, remove the profile override with `Remove-Item Env:SPRING_PROFILES_ACTIVE -ErrorAction SilentlyContinue`.

## Database startup

MySQL is required in every profile, and Flyway runs migrations at startup. See [local database setup](../infra/README.md) for preparing the database and environment variables. From the project root on Windows, after the local database has been initialized, run:

```powershell
& .\infra\Use-LocalDatabase.ps1
$env:SPRING_PROFILES_ACTIVE = 'dev'
mvn -f backend/pom.xml spring-boot:run
```

Use `paper` once the required Kite credentials are configured. Use `test` for automated tests with a database prepared for testing. The migration runner is also available independently as `mvn -f backend/pom.xml flyway:migrate` with a database connection configured in the environment.
