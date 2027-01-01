# LoanMe

A loan portal in Malawi kwacha. Borrowers see what a loan costs, apply, upload documents and follow their repayments. Administrators review applications, record payouts and payments, and manage accounts.

It is a demonstration project. It records payments but never moves money.

![The LoanMe home page](docs/images/landing.png)

[Take the tour](docs/tour.md) to see the main screens, including dark mode.

## Run it

You need Docker.

1. Copy `.env.example` to `.env`.
2. In `.env`, set `JWT_SECRET` to at least 32 random characters. `openssl rand -base64 48` makes one.
3. Set `SPRING_PROFILES_ACTIVE=demo` to start with sample people and loans.
4. Run `docker compose up -d --build`.

| Address | What is there |
|---|---|
| http://localhost:3000 | The portal |
| http://localhost:8025 | Every email the portal sends, caught by Mailpit |
| http://localhost:8080/swagger-ui.html | API reference |

With the demo profile you can sign in with the password `demo-password`:

| Email | Role |
|---|---|
| `borrower@loanme.test` | Borrower with a loan, a rejection and an open application |
| `admin@loanme.test` | Administrator |

To develop without Docker images, or to put the portal on a server, see [setup.md](setup.md).

## Loans

| Loan | Yearly rate | Amount | Term |
|---|---|---|---|
| Personal | 36% | MK100,000 to MK10,000,000 | 3 to 36 months |
| Business | 35% | MK250,000 to MK50,000,000 | 6 to 60 months |
| Vehicle | 33% | MK500,000 to MK30,000,000 | 6 to 60 months |
| Education | 30% | MK100,000 to MK5,000,000 | 6 to 48 months |
| Home | 30% | MK2,000,000 to MK50,000,000 | 12 to 240 months |

These are sample figures, stored in the `loan_products` table. Interest is charged on the remaining balance, with equal monthly payments. Reviewers see a warning when loan repayments would take more than 30% of take-home pay.

## How it is built

| Part | Made with |
|---|---|
| API, in `src` | Java 17, Spring Boot 3.5, PostgreSQL 15, Flyway |
| Web app, in `frontend` | SvelteKit, TypeScript, Tailwind CSS, pnpm |

The web app is static files served by nginx, which passes `/api` to the backend. Both share one address, so sign-in uses an HttpOnly cookie that page scripts cannot read.

- **Sign-in:** passwords are hashed with BCrypt. Five wrong passwords lock the account for 15 minutes. Changing a password signs out every other device.
- **Audit log:** sign-ins, decisions, payments and opened documents are recorded with who did them and when.
- **Uploads:** PDF, JPG and PNG up to 10 MB, checked by content and not only by name. Files are stored in the database. They are not scanned for viruses.

## Tests

| Command | What it checks |
|---|---|
| `./mvnw verify` | API and business rules, against a real PostgreSQL it starts itself |
| `pnpm run check` and `pnpm run test`, in `frontend` | Types and web app logic |
| `pnpm run test:e2e`, in `frontend` | Full journeys and accessibility in a browser |

The browser tests need the stack running with the demo profile, and a browser: `pnpm exec playwright install chromium`. CI runs all of these on every pull request.
