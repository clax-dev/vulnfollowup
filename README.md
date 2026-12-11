# VulnFollowUp

[![Backend CI](https://github.com/clax-dev/vulnfollowup/actions/workflows/backend.yml/badge.svg?branch=develop)](https://github.com/clax-dev/vulnfollowup/actions/workflows/backend.yml)
[![Frontend CI/CD](https://github.com/clax-dev/vulnfollowup/actions/workflows/frontend.yml/badge.svg?branch=develop)](https://github.com/clax-dev/vulnfollowup/actions/workflows/frontend.yml)

Platform to register, prioritise (CVSS) and track vulnerabilities through their lifecycle, with the affected assets and ICT providers.
Intermodular project · 2nd year DAM · Instituto Nebrija de Formación Profesional · 2026-2027.

**Current milestone:** progress delivery `v0.6` (60 %). Project report: [`docs/memoria/memoria-entrega-1-v0.6.pdf`](docs/memoria/memoria-entrega-1-v0.6.pdf) (source: [`memoria.md`](docs/memoria/memoria.md)) (in Spanish).

## Contents

1. [Tech stack](#tech-stack)
2. [Repository structure](#repository-structure)
3. [Running the backend](#running-the-backend)
4. [HTTPS (SSL)](#https-ssl)
5. [Importing vulnerabilities from JSON](#importing-vulnerabilities-from-json)
6. [Running the tests](#running-the-tests)
7. [Running the web client](#running-the-web-client)
8. [UI/UX Design & Prototypes](#uiux-design--prototypes)
9. [Team](#team)

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 25, Spring Boot 4.1.2 (Web MVC, Security, OAuth2 Resource Server / JWT, Data JPA, Validation), Maven 3.10 (wrapper) |
| Database | PostgreSQL 16 (Docker Compose) · JDBC driver 42.7 · SQL scripts in `backend/sql/` |
| Server | Embedded Tomcat 11 · HTTP 8080 (development) · HTTPS 8443 (`ssl` profile, certificate generated with `keytool`) |
| Web client | Ionic React 9, React 19, TypeScript 5.9, Vite 8, Tailwind CSS 3 · deployed on Vercel |
| Android app | Kotlin 2.2, Jetpack Compose, Retrofit 2.11 · minSdk 26, compileSdk 36 |
| Tests and CI | JUnit 5, Postman collection run with Newman 6, GitHub Actions |

## Repository structure

```
vulnfollowup/
├── backend/                Spring Boot REST API (AD + PSP + SGE)
│   ├── sql/                schema.sql, data.sql (roles and users), demo-data.sql, reset.sql
│   ├── certs/              local HTTPS certificate (not committed)
│   ├── tests/              Postman collection and environment
│   └── documentacion/      ER diagram
├── database/               Pointer to the SQL scripts and the ER diagram
├── data/                   JSON files for the importer (valid file and file with errors)
├── desktop-client/         Web client (DI)
├── android-app/            Android app (PMDM)
├── docs/
│   ├── memoria/            Project report (PDF)
│   ├── casos-de-uso/       Use cases and flow diagrams
│   ├── ui/                 Wireframes (web and mobile), PNG and SVG
│   ├── api/                API guide
│   ├── di/ · android/      Style guide, client documentation
│   ├── sostenibilidad/ · digitalizacion/ · ipe/ · sge/ · english/   Cross-module work
│   ├── DECISIONES.md       Technical decisions log
│   ├── DEFENSA.md          Technical Q&A for the defence
│   └── USO_IA.md           AI usage declaration
├── docker-compose.yml      PostgreSQL for local development
└── .env.example            Template for the database password
```

## Running the backend

Requirements: **JDK 25** and **Docker** (or a local PostgreSQL).

**1. Start the database.** Copy `.env.example` to `.env` (repository root), choose a password and run:

```powershell
docker compose up -d
```

It starts PostgreSQL 16 with the `vulnfollowup` user and database. Stop it with `docker compose stop`.
Without Docker, create them by hand in `psql`: `CREATE ROLE vulnfollowup LOGIN;`, `\password vulnfollowup`, `CREATE DATABASE vulnfollowup OWNER vulnfollowup;`.

**2. Configure the secrets.** In `backend/src/main/resources/`, copy `application-local.properties.example` to `application-local.properties` and fill in:
- `spring.datasource.password`: the password from step 1.
- `jwt.secret`: a random secret of at least 32 characters (PowerShell: `[Convert]::ToBase64String((1..48 | ForEach-Object { Get-Random -Maximum 256 }))`).
- `SSL_KEYSTORE_PASSWORD`: only for HTTPS (next section).

This file is ignored by git: credentials are never committed.

**3. Start the API** from the `backend` folder:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

On startup it creates the tables (`schema.sql`) and loads the roles, the test users (`data.sql`) and the demo data (`demo-data.sql`: 6 providers, 12 assets, 23 vulnerabilities). The scripts can be run again safely. `backend/sql/reset.sql` drops every table: run it by hand only.

### Test users

| User | Password | Role | Can |
|---|---|---|---|
| `admin` | `Admin2026!` | ADMIN | Everything, including ICT providers |
| `analyst` | `Analyst2026!` | ANALYST | Read, create, edit, change status, assess and import |
| `viewer` | `Viewer2026!` | VIEWER | Read only |

Fake passwords for local testing only. The database stores their BCrypt hash.

API guide with examples: [docs/api/GUIA_API.md](docs/api/GUIA_API.md) (in Spanish).

## HTTPS (SSL)

The API runs over HTTPS on port **8443** with the `ssl` profile, using a self-signed certificate for local development.

**1. Generate the certificate** (once, from the `backend` folder). `keytool` comes with the JDK:

```powershell
mkdir certs
keytool -genkeypair -alias vulnfollowup -keyalg RSA -keysize 2048 -storetype PKCS12 `
  -keystore certs/vulnfollowup.p12 -validity 365 -dname "CN=localhost" `
  -ext "SAN=dns:localhost,ip:127.0.0.1" -storepass <your-password>
```

**2.** Put the same password in `application-local.properties`: `SSL_KEYSTORE_PASSWORD=<your-password>`.

**3. Start the API with the `ssl` profile:**

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=ssl
```

The API is now at `https://localhost:8443/api`. The certificate is self-signed, so browsers and Postman will warn about it (see [Running the tests](#running-the-tests)).
The `.p12` file contains the private key: it is ignored by git (`*.p12`). Without the `ssl` profile the API runs on `http://localhost:8080`, which the clients use during development.

## Importing vulnerabilities from JSON

`POST /api/imports/vulnerabilities` (ADMIN or ANALYST) with the content of a JSON file as the request body:

```powershell
curl.exe -k -X POST https://localhost:8443/api/imports/vulnerabilities `
  -H "Authorization: Bearer <token>" -H "Content-Type: application/json" `
  --data-binary "@data/vulnerabilidades.json"
```

- The response is **`202 Accepted`** with a `jobId`: the import runs in the background, in a thread of an `ExecutorService`.
- `GET /api/imports/{jobId}` returns the status (`PENDING`, `RUNNING`, `COMPLETED` or `FAILED`) and the error report.
- The whole file is imported in **one transaction**: if any item is invalid, nothing is saved (full rollback) and the report lists every error with its position.

Sample files in [`data/`](data/README.md): `vulnerabilidades.json` (22 valid items) and `vulnerabilidades-con-errores.json` (6 errors, for the rollback demo).

## Running the tests

**Unit and integration tests** (need the database from step 1):

```powershell
cd backend
.\mvnw.cmd verify
```

They include the lost-update test (`@Version` with two concurrent users) and the end-to-end import tests.

**Postman collection** (`backend/tests/`): 33 requests covering login with the three roles, unauthorised and forbidden requests, assets, vulnerabilities with filters and CVSS validation, status lifecycle with optimistic locking, and the JSON import (valid file and rollback).

1. Start the API with the `ssl` profile.
2. In Postman: **Import** both `backend/tests/VulnFollowUp.postman_collection.json` and `backend/tests/VulnFollowUp.postman_environment.json`, and select the environment *VulnFollowUp local (HTTPS)*.
3. Disable *Settings → General → SSL certificate verification* (self-signed certificate).
4. Run the whole collection in order (*Run collection*).

Or from the command line with Newman:

```powershell
npx newman run backend/tests/VulnFollowUp.postman_collection.json -e backend/tests/VulnFollowUp.postman_environment.json --insecure
```

The **backend CI** (GitHub Actions) runs the tests, starts the API over HTTPS with a temporary certificate and runs this collection with Newman on every pull request.

## Running the web client

Live version (front end only, the API is not deployed yet): https://vulnfollowup.vercel.app

Requirements: Node.js 22 and the backend running on `http://localhost:8080`.

```powershell
cd desktop-client
npm install
npm run dev
```

Open `http://localhost:5173` and log in with a test user. More details in [desktop-client/README.md](desktop-client/README.md).

## UI/UX Design & Prototypes

- **Wireframes** (static export, no external access needed): [`docs/ui/`](docs/ui/README.md)
  - Web client: login, list with filters (desktop and mobile), detail and create form.
  - Android app: login, list and detail.
- **Navigation flow and endpoints of each screen:** [`docs/ui/README.md`](docs/ui/README.md).
- **Style guide** (colours, contrast, components): [`docs/di/guia-estilo.md`](docs/di/guia-estilo.md).
- **Figma (public, read-only):** [interactive prototype of the Android app](https://www.figma.com/proto/WZsXzVMvAnY1yrpYXThJKL/VulnFollowUp---App-m%C3%B3vil?node-id=2-5&starting-point-node-id=2%3A5&scaling=scale-down) (login → list → detail) · [design file](https://www.figma.com/design/WZsXzVMvAnY1yrpYXThJKL/VulnFollowUp---App-m%C3%B3vil).

## Team

- Guillermo Prat Astillero — Backend: data access, services and processes
- Jorge González Gómez — Web client (Interface Development), CI/CD
- Yoel Carretero — Android app (Mobile development)

Team workflow: [CONTRIBUTING.md](CONTRIBUTING.md) (in Spanish).
