# N4 Clinic

N4 Clinic is a clinic appointment system I built as a full-stack project. It has four Vue portals and five Spring services behind an API gateway. Patients can book a doctor, keep a printable receipt, and follow prescriptions and pickup orders. Doctors complete visits and issue prescriptions. Pharmacists review those prescriptions, reserve stock, prepare orders, and dispense medicine. Admins manage bookings, schedules, medicine stock, and a few resilience demos.

The project is a working demo. It uses a real TiDB Cloud database, so it behaves like a deployed system, but it is not a production clinic product. The limits are listed near the end.

## What you can do

The patient portal covers registration, sign in, doctor and department search, booking, cancellation, a printable registration slip, prescription history, and pharmacy pickup orders. It also has an AI symptom helper and an English/Chinese switch.

The doctor portal shows only that doctor's appointments. A doctor can complete a visit and issue one prescription with several medicines. Each medicine has a dose, times per day, duration, and quantity. If a pharmacist rejects the prescription, the doctor can edit it and resubmit.

The pharmacist portal is the review and dispensing desk. A pharmacist approves or rejects a prescription, sees the full dosage on every item, marks a reserved order as ready, dispenses it, or cancels the reservation and releases stock.

The admin portal shows all bookings, manages doctor schedules, manages medicines and stock, and runs small checks for the gateway, load balancer, Nacos configuration, and Sentinel fallback.

All four portals share the same visual system, language toggle, portal switcher, password visibility control, and button behavior.

## Portals

| Portal | Address | Who uses it |
| --- | --- | --- |
| Patient | `http://localhost:5173` | Patients |
| Admin | `http://localhost:5174` | Clinic admins |
| Doctor | `http://localhost:5175` | Doctors |
| Pharmacist | `http://localhost:5176` | Pharmacists |
| API gateway | `http://localhost:7000` | Every portal request |

## Technology

| Layer | What I used |
| --- | --- |
| Runtime | Java 17, Spring Boot 3.0.2 |
| Cloud stack | Spring Cloud 2022.0.0, Spring Cloud Alibaba 2022.0.0.0 |
| Service discovery and config | Nacos 2.3.2 |
| Service calls | OpenFeign and Spring Cloud LoadBalancer |
| Resilience | Sentinel 1.8.6 |
| Cache | Redis 7 with Spring Cache |
| Database | TiDB Cloud through the MySQL protocol, MyBatis-Plus 3.5.3.1 |
| Security | HMAC-SHA256 JWT, PBKDF2-HMAC-SHA256 passwords |
| Frontend | Vue 3 and Vite |
| Packaging | Docker Compose |
| AI triage | DeepSeek Chat API with a rule-based fallback |

## Main flows

### Booking

A patient picks a schedule. The appointment service checks that the patient exists and does not already have an active booking for that schedule. It asks the schedule service to take one slot, then stores the appointment as `BOOKED`. Cancelling changes the appointment to `CANCELLED` and gives the slot back. If the insert fails after a slot is taken, the service tries to release the slot.

### Visit and prescription

A doctor sees appointments whose schedule belongs to them. Completing a visit sets it to `COMPLETED`. A prescription is accepted only for a completed visit owned by the same doctor. A visit can have one active prescription. A rejected prescription can be edited and sent back to the pharmacist instead of creating a second active prescription for the same visit.

### Pharmacy

A prescription starts as `RECEIVED`. The pharmacist sets it to `APPROVED` or `REJECTED`. Only an approved prescription can be ordered.

| Record | Statuses |
| --- | --- |
| Appointment | `BOOKED`, `COMPLETED`, `CANCELLED` |
| Prescription | `RECEIVED`, `APPROVED`, `REJECTED`, `ORDERED`, `DISPENSED` |
| Pickup order | `RESERVED`, `READY`, `DISPENSED`, `CANCELLED` |
| Medicine | on-hand stock and reserved stock |

When a patient orders, stock is reserved and the order becomes `RESERVED`. The pharmacist marks it `READY`. Dispensing deducts the stock, releases the reservation, and marks both the order and prescription `DISPENSED`. Cancelling a reserved or ready order releases the reservation and puts the prescription back to `APPROVED`.

## Security

The API gateway is the only public entry point. It checks the JWT, then passes the user id, role, and display name to the service. Service ports `8071`, `8072`, `8081`, `8091`, and `8092` are bound to `127.0.0.1` for local debugging. Only the gateway on `7000` is exposed for the portals.

The JWT is signed with HMAC-SHA256 and expires after 24 hours. The claims are serialized with Jackson, so quotes or backslashes in a name cannot break the token. The services also check ownership: a patient can only book, cancel, or read their own records; a doctor only gets their own appointments from the staff list; the pharmacy checks that an ordered prescription belongs to the caller; and schedule writes accept admins only.

Passwords use PBKDF2-HMAC-SHA256 with 120,000 iterations, a random 16-byte salt, and a 256-bit key. The password is never returned to the client. Older plain-text seed passwords are upgraded at startup and on the next successful login.

Usernames are trimmed and matched without case, so `Denji`, `denji`, and `DENJI` reach the same account. Registration also rejects case-only duplicates. Passwords remain case-sensitive.

The admin console only accepts accounts with the `ADMIN` role. The demo accounts are listed below.

The real credentials live in `.env`. That file is ignored by Git. `.env.example` holds the same keys with safe placeholder values, so another person can see what to fill in without seeing your real password or JWT secret.

A few things are still demo-level. Tokens are kept in memory, so a full page refresh signs the user out. There is no refresh token, revocation, MFA, or login rate limit. CORS is open for local development. There is no audit trail or stock movement ledger. I would fix those before calling this production ready.

## Data

TiDB Cloud stores the data. Redis only holds cache entries and can be flushed without losing records. Nacos handles discovery and the live booking switch. Sentinel protects booking and pharmacy writes.

| Table | Contents |
| --- | --- |
| `t_patient` | Accounts and roles: patient, doctor, admin, pharmacist |
| `t_schedule` | Doctor shift, date, time slot, fee, quota |
| `t_appointment` | Booking records and status |
| `t_medicine` | Medicine, price, on-hand stock, reserved stock |
| `t_prescription` | Prescription header and status |
| `t_prescription_item` | Medicine, dose, times per day, duration, quantity |
| `t_pharmacy_order` | Pickup order and total |
| `t_order_item` | Medicine and quantity inside an order |

`db/init.sql` creates the tables and demo data. `db/reset.sql` drops the tables, so only use it when you want to start the demo again.

## Running it locally

You need Docker, a TiDB Cloud database, and a `.env` file.

1. Copy `.env.example` to `.env` and replace the placeholder values with your database values. Set `JWT_SECRET` to a long random string. `DEEPSEEK_API_KEY` is optional; without it, the AI endpoint falls back to the rule-based message.
2. Create the `appointment_db` database and run `db/init.sql` against it with a MySQL-compatible client. The seed creates the demo accounts, schedules, appointments, medicines, and one prescription.
3. Start the stack:

   ```bash
   docker compose up -d
   ```

4. Wait for the gateway, Nacos, Redis, the services, and the four portals to come up. Then open the portal addresses above.

The one-shot `build` service runs `mvn install` and skips tests. The portal containers serve Vite in development mode. To stop everything, run `docker compose down`.

If the schema changes, flush the Redis cache before testing again so old serialized objects are not reused.

## Tests I ran

The repository has 14 backend unit tests. I ran all of them and they passed.

- Appointment service, 2 tests: a successful booking, and quota release when the appointment insert fails.
- Pharmacy service, 10 tests: approve and reject, order reservation, cancellation, dispensing, multi-medicine prescriptions with structured dosage, the one-active-prescription rule, and edit/resubmit of rejected prescriptions.
- Patient service, 2 tests: case-insensitive username matching and blank usernames.

I also ran authorization checks through the gateway with patient, admin, doctor, and pharmacist tokens. A patient could read their own records and was blocked from another patient's records, the full patient list, the full appointment list, the full prescription list, schedule writes, and ordering another person's prescription. A doctor only received their own appointments. Admin staff access worked, and a pharmacist could not add a schedule.

On the frontend, I built all four portals with Vite and opened each one in a browser. I signed in as each role and checked the main pages. There were no console errors, and the design detector returned no issues. I kept the live browser checks read-only so the demo data stayed stable; the booking and pharmacy state changes are covered by the unit tests.

There is no CI pipeline and no automated browser suite yet. The tests are unit tests plus the manual authorization and UI checks above. To rerun the backend tests from the project root:

```bash
mvn test
```

To build a portal, run Vite inside its folder:

```bash
cd front-end && npx vite build
```

Use the same command in `admin-portal`, `doctor-portal`, and `pharmacist-portal`.

## Known limits

The demo uses one shared TiDB database and a remote cluster, so a slow or dropped connection can interrupt a request. The seed is manual. The portals do not have a frontend test suite. There are no database foreign keys or check constraints, so the services enforce most invariants in code. The pharmacy has no separate audit history or stock movement ledger. Prescriptions keep the patient, doctor, and creation time, but not the user who reviewed or dispensed them. Currency is fixed to `¥`, and dates are stored and shown in a single timezone.

I would add a shared portal runtime for auth and requests, move i18n out of the admin portal, split the admin console by concern, add audit columns and a stock ledger, and add an automated browser verification flow before extending the project much further.

## Project layout

```text
api-gateway/            Gateway, CORS, JWT validation, retries
service-patient/        Login, registration, accounts, password hashing
service-schedule/       Doctor schedules, quotas, booking switch
service-appointment/    Bookings, cancellation, completion, AI triage
service-pharmacy/       Medicines, prescriptions, orders, stock
appointment-common/     Shared entities and the Result envelope
front-end/              Patient portal, port 5173
admin-portal/           Admin portal, port 5174
doctor-portal/          Doctor portal, port 5175
pharmacist-portal/      Pharmacist portal, port 5176
shared/                 Shared Vue components, CSS, i18n, API and formatting helpers
db/                     Schema, seed data, reset script
```

## Demo accounts

These are seed accounts for the demo. Change them before using the project anywhere real.

| Role | Username | Password |
| --- | --- | --- |
| Admin | `Denji` | `Denji#1769` |
| Doctor | `dr.malik` | `Dr.malik#1769` |
| Doctor | `dr.ayesha` | `Dr.ayesha#1769` |
| Pharmacist | `pharmacist` | `Pharmacist#1769` |
| Patient | `sara` | `Sara#1769` |
| Patient | `ahmed` | `Ahmed#1769` |

The seed has one admin, 10 doctors, 8 patients, and one pharmacist. Doctor usernames follow `dr.<lastname>` and their passwords follow `Dr.<lastname>#1769`, so `dr.nasir` uses `Dr.nasir#1769`. Patient usernames are the short name, as in `sara`, with the matching password `Sara#1769`.
