# Backend

Java 21+ Spring Boot application. Market data, indicators, signal logic, risk checks, persistence and paper trading will be implemented here.

## Run locally

Use JDK 21 or later and Maven 3.6.3 or later. From this directory, run:

```powershell
mvn spring-boot:run
```

On the initial Windows development machine, Temurin 21 was installed separately from Java 17. If Maven still reports Java 17, select the installed JDK in the current PowerShell session before running Maven:

```powershell
$env:JAVA_HOME = Join-Path $env:LOCALAPPDATA 'StrikePulse\jdk\jdk-21.0.13.1+2'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
mvn -version
```

Visit `http://localhost:8080/actuator/health`. The expected response is `{"status":"UP"}`.

The default HTTP port is 8080. Set the `STRIKEPULSE_PORT` environment variable to a valid port to override it. Invalid port configuration prevents the application from starting.

Run the automated startup and HTTP health checks with `mvn test`. Build the executable JAR with `mvn clean package`.
