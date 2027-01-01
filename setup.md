# Setup

The [readme](readme.md) has the quickest way to run everything. This page covers development and putting the portal on a server.

## Develop

You need Java 17 or newer, Node.js 22 or newer, pnpm and Docker.

Start the database and the mail catcher:

```bash
docker compose up -d postgres mailpit
```

Compose reads the whole file first, so `JWT_SECRET` must be set in `.env` even for this.

Start the API on port 8080. It does not read `.env`, so pass the settings in:

```bash
export JWT_SECRET=local-only-secret-at-least-32-characters
export COOKIE_SECURE=false
export SPRING_PROFILES_ACTIVE=demo
export APP_URL=http://localhost:5173
export MAIL_HOST=localhost MAIL_PORT=1025 MAIL_TLS_REQUIRED=false
./mvnw spring-boot:run
```

In PowerShell, write `$env:JWT_SECRET = "..."` and run `./mvnw.cmd spring-boot:run`.

Start the web app on http://localhost:5173:

```bash
cd frontend
pnpm install
pnpm run dev
```

Flyway creates and updates the tables when the API starts. To change the database, add a new file in `src/main/resources/db/migration`. Do not edit one that has already run.

## Put it on a server

Compose opens its ports on the server itself only, so the portal needs a web server in front that handles https and passes requests to port 3000.

Set these in `.env`:

| Setting | Value |
|---|---|
| `JWT_SECRET` | 32 or more random characters. Changing it signs everyone out. |
| `DATABASE_PASSWORD` | A strong password, set before the first start |
| `COOKIE_SECURE` | `true` |
| `APP_URL` | The public https address. Links in emails start with it. |
| `ADMIN_EMAIL`, `ADMIN_PASSWORD` | The first administrator, created at startup |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD` | Your mail provider. The port is usually 587. |
| `MAIL_FROM` | An address your provider lets you send from |
| `MAIL_TLS_REQUIRED` | `true` |
| `SPRING_PROFILES_ACTIVE` | Leave empty. The demo profile creates accounts with a known password. |

Before real people use it:

- Back up the database. It holds everything, including uploaded documents.
- Check the rates and limits in `loan_products`.
- Scan uploads for viruses if staff will open files from strangers.

`/actuator/health` on port 8080 reports whether the API and its database are up.

## Releases

Every push to `main` builds the API image and publishes it to Docker Hub as `loanportal`. The web app image is not published. Compose builds it from `frontend`.
