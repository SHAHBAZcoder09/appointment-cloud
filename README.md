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

You need Docker Desktop, a database the services can reach, and a `.env` file. There are two ways to get the project, and they behave differently.

| | Way 1: a folder from me | Way 2: the repo from GitHub |
| --- | --- | --- |
| Where it comes from | USB drive, external disk, or a direct copy | `git clone` |
| `offline/` folder | Included | Not included (Git ignores it) |
| Docker images | Loaded from `offline/n4-images.tar` | Pulled from Docker Hub |
| Java and npm packages | Restored from `offline/*.tgz` | Downloaded from Maven Central and npm |
| Downloads during setup | None, apart from Docker Desktop | About 1 GB or more, in many files |
| Works if the laptop must stay under 20 MB per download | Yes | No |

Use Way 1 if the laptop has a slow link, a data cap, or a rule against large downloads. Use Way 2 only if it has a normal internet connection and disk space.

### Step 0: both ways

1. Install Docker Desktop and start it. On Windows keep the Linux containers mode. Docker Desktop is the one large download in this setup, about 500 MB, and it is required either way.
2. Get `.env`. Ask me for the real file, or copy `.env.example` to `.env` and fill these keys:

   | Key | What to put there |
   | --- | --- |
   | `TIDB_URL` | JDBC URL of the TiDB/MySQL database |
   | `TIDB_USERNAME`, `TIDB_PASSWORD` | Database login |
   | `JWT_SECRET` | A long random string |
   | `NACOS_ADDR`, `SENTINEL_DASHBOARD` | Keep the defaults unless you changed them |
   | `REDIS_HOST`, `REDIS_PORT` | Keep `redis` and `6379` inside Compose |
   | `DEEPSEEK_API_KEY` | Optional; empty uses the rule-based fallback |

   `.env` goes next to `docker-compose.yml`. It is ignored by Git, so a GitHub clone never contains it.
3. Make sure the database is reachable. Either use my TiDB Cloud cluster and ask me to allow your public IP, or create your own TiDB/MySQL database, make an `appointment_db` database, and run `db/init.sql` in it. That script creates the tables and the demo data. The offline images do not make the database local: the services still need Wi-Fi to reach TiDB Cloud, unless you point `TIDB_URL` at a local MySQL/TiDB.
4. Free these ports: `5173`, `5174`, `5175`, `5176`, `7000`, `8848`, `8858`, `6379`. Port `6379` often conflicts with a local Redis.
5. Keep at least 4 GB of free disk for Docker images and build output.

### Way 1: you received the folder from me

The folder already contains `.env`, the Docker images, the Maven cache, and the four portal dependency bundles. Nothing below is downloaded from the internet.

| File in `offline/` | Size | Used for |
| --- | --- | --- |
| `n4-images.tar` | about 711 MB | `maven`, `node`, `nacos`, `redis`, `sentinel` images |
| `maven-cache.tgz` | about 98 MB | Java dependencies for the build |
| `front-node-modules.tgz` | about 11 MB | patient portal `node_modules` |
| `admin-node-modules.tgz` | about 10 MB | admin portal |
| `doctor-node-modules.tgz` | about 10 MB | doctor portal |
| `pharmacist-node-modules.tgz` | about 14 MB | pharmacist portal |

1. Copy the **whole** folder, including `offline/`, to the laptop. For example `E:\project\clouddemo\appointment-cloud`.
2. Open PowerShell in that folder and load the images once:

   ```powershell
   docker load -i offline\n4-images.tar
   ```

   **Good:** the output lists the `maven`, `node`, `nacos`, `redis`, and `sentinel` images. Loading can take a few minutes.

   **If the file is missing:** you copied only the source. Copy `offline/` too, or use Way 2.

   **If it says `no space left on device`:** free at least 3 GB on the Docker disk and run it again.

   **If it says an image already exists:** that is fine, Docker keeps the existing one.

   **If it stops with `unexpected EOF` or a checksum error:** the copied tar is incomplete. Copy `offline/n4-images.tar` again, then rerun the command.

   **If you started `docker compose up -d` before this step:** it will try to pull the images from Docker Hub. Run `docker compose down`, then load the tar as above and start again.

3. Start the stack:

   ```powershell
   docker compose up -d
   ```

4. Wait 1 to 2 minutes, then check:

   ```powershell
   docker compose ps
   ```

   **Good:** the gateway, Nacos, Redis, Sentinel, the five services, and the four portals show `Up`. `appointment-build` shows `Exited (0)`. That is correct: it is a one-time Maven build, not a server.

   **If `appointment-build` shows `Exited (1)`:** the build failed. Run `docker compose logs build --tail=80` and read the first error.

   **If a portal shows `Restarting (127)` or keeps restarting:** the copied `node_modules` folder is incomplete, so the container skips the restore. Delete the four folders and start again:

   ```powershell
   docker compose down
   Remove-Item -Recurse -Force front-end\node_modules
   Remove-Item -Recurse -Force admin-portal\node_modules
   Remove-Item -Recurse -Force doctor-portal\node_modules
   Remove-Item -Recurse -Force pharmacist-portal\node_modules
   docker compose up -d
   ```

   On macOS or Linux use `rm -rf` instead of `Remove-Item`. Docker will unpack the bundles from `offline/`, so no download is needed.

5. Open the four portal addresses in the table above. **Good:** each one shows a login page and you can sign in with a demo account.

   **If the page loads but signing in says network error:** the backend is still starting or the database is unreachable. Wait one minute, then run `docker compose logs gateway patient --tail=60`.

   **If the log says `Access denied` or `connection timed out` for TiDB:** check `TIDB_*` in `.env`, the laptop's internet, and the IP allowlist on the TiDB side.

### Way 2: you cloned the repository

The repo has no `.env` and no `offline/`. Docker pulls the base images, Maven downloads the Java dependencies, and every portal runs `npm install`.

> This downloads about 1 GB or more in total. Individual Docker layers and npm packages can be small, but several image layers are far larger than 20 MB. If the laptop must not download any file over 20 MB, Way 2 cannot satisfy that rule. Use Way 1.

1. Clone and enter the folder:

   ```bash
   git clone <repository-url> appointment-cloud
   cd appointment-cloud
   ```

2. Create `.env` from `.env.example` and fill in the values from Step 0. The demo accounts only exist after `db/init.sql` has run on the database in `.env`.
3. Start the stack:

   ```bash
   docker compose up -d
   ```

4. Check `docker compose ps` and `docker compose logs build --tail=80`.

   **Good:** same result as Way 1: the running services show `Up`, and the build shows `Exited (0)`.

   **If the image pull is interrupted:** run `docker compose up -d` again. Docker continues from the layers it already has.

   **If the Maven build fails on a dependency:** the build container could not reach Maven Central. Run `docker compose run --rm build` to retry. The `maven-cache` volume keeps the finished downloads.

   **If a portal shows `Restarting (127)`:** `npm install` did not finish. Delete that portal's `node_modules` and run `docker compose up -d` again; it will reinstall from npm.

   **If a portal is `Up` but shows a blank page:** run `docker compose logs frontend --tail=60`; a failed install usually appears there.

### If something is still wrong

Use these commands before changing anything:

```powershell
docker compose ps
docker compose logs build --tail=80
docker compose logs gateway --tail=80
docker compose logs frontend --tail=60
```

| What you see | Likely cause | What to try |
| --- | --- | --- |
| `appointment-build` `Exited (0)` | Normal | Nothing; the build finished |
| `Exited (1)` | Compile error or missing dependency | Read the first error in `docker compose logs build` |
| Portal `Restarting (127)` | Incomplete `node_modules` | Delete that portal's `node_modules`, then `docker compose up -d` |
| `port is already allocated` | Another program uses a host port | Stop it, or change the left side of the port mapping in `docker-compose.yml` |
| Gateway `Up`, portals answer, sign-in fails | Database unreachable or seed missing | Check `.env`, the TiDB IP allowlist, and run `db/init.sql` |
| Nacos stays unhealthy | First start is slow or low memory | Wait 60 seconds; if it stays unhealthy, `docker compose restart nacos` |
| `docker load` out of space | Docker disk full | `docker system prune` and free 3 GB, then load again |
| Everything was working yesterday | Old containers or cache | `docker compose down` then `docker compose up -d` |

To stop the stack, run `docker compose down`. To start it again later, run `docker compose up -d`; the images and caches stay on disk, so Way 1 does not need `docker load` again.

The one-shot `build` service runs `mvn install` and skips tests. The portal containers serve Vite in development mode.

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
