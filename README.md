# VulnFollowUp

Platform to manage and prioritise vulnerabilities.
Intermodular project · 2nd year DAM · Instituto Nebrija de Formación Profesional · 2026-2027.

> Work in progress. This README will be completed with installation, configuration and usage instructions.

## Repository structure

```
vulnfollowup/
├── backend/          REST API and ICT providers (PSP + AD + SGE) · Spring Boot
├── desktop-client/   Desktop client / web SPA (DI)
├── android-app/      Mobile application (PMDM)
├── database/         SQL scripts and initial data
├── data/             JSON/CSV load files
└── docs/             Project documentation
    ├── api/              API documentation
    ├── english/          Glossary, executive summary, script and video
    ├── ipe/              Lean Canvas, budget, meeting minutes
    ├── sge/              ICT provider management process
    ├── digitalizacion/
    ├── sostenibilidad/
    ├── di/ · android/    Wireframes, style guide, test scripts
    ├── capturas/         Screenshots
    ├── memoria/          Final report (PDF)
    ├── DECISIONES.md     Technical decisions log (in Spanish)
    ├── USO_IA.md         AI usage declaration (in Spanish)
    └── ROADMAP.md        Work plan (in Spanish)
```

## Running the backend (local)

Requirements: JDK 25 and PostgreSQL (tested with version 18).

1. Create the database user and the database, once per computer. Connect with `psql -U postgres -h localhost` and run:

   ```sql
   CREATE ROLE vulnfollowup LOGIN;
   \password vulnfollowup
   CREATE DATABASE vulnfollowup OWNER vulnfollowup;
   ```

2. In `backend/src/main/resources/`, copy `application-local.properties.example` to `application-local.properties` and fill in:
   - `spring.datasource.password`: the password chosen in step 1.
   - `jwt.secret`: a random secret of at least 32 characters, used to sign the login tokens. Generate one in PowerShell:

     ```powershell
     [Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))
     ```

   This file is ignored by git: never commit it.
3. Make sure `JAVA_HOME` points to JDK 25 and start the backend **from the `backend` folder**:

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

The tables, the three roles and the test users are created on startup. `backend/sql/reset.sql` drops every table: run it by hand only.
If the backend fails on startup after pulling changes to `schema.sql`, your tables are out of date: run `reset.sql` and start again.

API guide with examples: [docs/api/GUIA_API.md](docs/api/GUIA_API.md) (in Spanish).
Docker Compose support is planned (#6).

### Test users

One user per role. The passwords are fake and only for local testing: never use real passwords here.
The database only stores their BCrypt hash.

| User | Password | Role |
|---|---|---|
| `admin` | `Admin2026!` | ADMIN |
| `analyst` | `Analyst2026!` | ANALYST |
| `viewer` | `Viewer2026!` | VIEWER |

## Team

- Guillermo Prat Astillero — Backend: data access, services and processes
- Jorge González Gómez — Desktop / web client (Interface Development)
- Yoel Carretero — Android app (Mobile development)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) (team workflow, in Spanish).
