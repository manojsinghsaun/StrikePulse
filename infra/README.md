# Infrastructure

Local environment and deployment configuration will be maintained here as the relevant stories are implemented. Credentials must be provided through secure external configuration.

## Native MySQL

StrikePulse uses the existing Windows `MySQL80` service at `127.0.0.1:3306`. Its data is managed by MySQL in the server's native data directory. The schema is `strikepulse`, and the dedicated application account is `strikepulse_app`.

From the project root, select Java 21 as described in `backend/README.md`, then run once:

```powershell
& .\infra\Use-LocalDatabase.ps1 -Initialize
mvn -f backend/pom.xml flyway:migrate
```

Enter your existing MySQL administrator password at the local MySQL prompt. The script generates a random application password and saves it using Windows current-user credential encryption at `%LOCALAPPDATA%\StrikePulse\mysql\native-app.credential.xml`. The administrator password is not saved. If provisioning fails, review the local error before retrying. Later sessions use `& .\infra\Use-LocalDatabase.ps1` to load application credentials into the current process.

Flyway migration scripts are append-only, and the clean command is disabled. MySQL DDL can auto-commit, so destructive schema changes require an explicit recovery plan and backups. Regular service restarts preserve the database files.
