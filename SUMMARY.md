# Project Summary

- **Project:** StrikePulse
- **Backend:** Java 21+, Spring Boot 3.5.16, Maven
- **Frontend:** React, if needed
- **Database:** Native MySQL Community Server 8.0.33 (local service running on port 3306, required in every profile; health exposes DB status)
- **Runtime:** Local Windows application and native MySQL service; no Docker or cloud deployment.
- **Status:** S01 in progress (8/100 stories complete).
- **Next story:** TRD-009 — Create CI quality checks.

## Completed stories

| Story ID | Story summary | Status | Commit |
| --- | --- | --- | --- |
| TRD-001 | Define product scope | Done | `51c58a2` |
| TRD-002 | Initialize Git repository and monorepo structure | Done | `7a55a86` |
| TRD-003 | Bootstrap Spring Boot API | Done | `a7da052` |
| TRD-004 | Separate configurations and secrets | Done | `93f2014` |
| TRD-005 | Set up native MySQL and Flyway migrations; DB health in all profiles | Done | `c418f4a`, `41aebac` |
| TRD-006 | Establish market domain model aligned with Zerodha Kite | Done | `31f2d0c` |
| TRD-007 | Introduce request correlation and structured logs | Done | `92dd3f3` |
| TRD-008 | Build developer test fixtures | Done | `9789e3e` |
