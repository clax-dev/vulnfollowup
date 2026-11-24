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

2. In `backend/src/main/resources/`, copy `application-local.properties.example` to `application-local.properties` and write the password chosen in step 1. This file is ignored by git.
3. Make sure `JAVA_HOME` points to JDK 25 and start the backend **from the `backend` folder**:

   ```powershell
   cd backend
   .\mvnw.cmd spring-boot:run
   ```

The tables and the three roles are created on startup. `backend/sql/reset.sql` drops every table: run it by hand only.
Docker Compose support is planned (#6).

## Team

- Guillermo Prat Astillero — Backend: data access, services and processes
- Jorge González Gómez — Desktop / web client (Interface Development)
- Yoel Carretero — Android app (Mobile development)

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md) (team workflow, in Spanish).
