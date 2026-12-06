# N4 Clinic — Cloud Appointment System

A Spring Cloud Alibaba clinic demo with three Vue portals, a pharmacy service, TiDB Cloud storage, Redis caching, Nacos discovery and Sentinel governance.

The whole stack starts with **one command**:

```bash
docker compose up -d
```

No shell scripts, no local Java or Node installation.

## Portals

| Portal | URL | Who uses it |
| --- | --- | --- |
| Patient | http://localhost:5173 | Patients: register, book, cancel, order medicine |
| Admin | http://localhost:5174 | Staff: all bookings, schedules, pharmacy, governance suite |
| Doctor | http://localhost:5175 | Doctors: own appointments, complete visits, issue prescriptions |
| Gateway | http://localhost:7000 | API entry point used by all portals |

## Services

| Module | Role | Port |
| --- | --- | --- |
| `api-gateway` | Routing, CORS, JWT filter, retries | 7000 |
| `service-patient` | Login, JWT, registration, PBKDF2 passwords | 8071 / 8072 |
| `service-schedule` | Doctor schedules, quotas, Redis cache, Nacos config | 8081 |
| `service-appointment` | Booking, Feign calls, LoadBalancer, Sentinel, AI | 8091 |
| `service-pharmacy` | Medicines, prescriptions, pickup orders, stock | 8092 |
| `front-end` | Patient portal | 5173 |
| `admin-portal` | Admin console | 5174 |
| `doctor-portal` | Doctor console | 5175 |
| Nacos | Service discovery + config | 8848 |
| Redis | Cache | 6379 |
| Sentinel dashboard | Rate limiting / fallback demos | 8858 |

## Features

- Patient registration with a strong-password policy, login and JWT sessions.
- Patient booking with live slot validation, cancellation and pharmacy pickup orders.
- Admin view of every appointment, specialist schedules, pharmacy inventory and governance tests.
- Doctor portal showing only that doctor's appointments; complete a visit and issue a prescription.
- Prescription → pickup order → stock deduction flow with an optimistic UI (`SAVING…`).
- Role separation: `ADMIN`, `DOCTOR`, `PATIENT`; patients can only book, doctors can only prescribe for their own completed appointments.
- Redis caching for patients, schedules, appointments, medicines, prescriptions and orders.
- Password storage with PBKDF2-HMAC-SHA256 (120,000 iterations + random salt).

## Run on the teacher PC (USB copy)

### What to copy

Copy the **whole project folder**, including these local-only items:

```text
.env                  real TiDB / JWT credentials
offline/              Docker images + Maven cache + node_modules bundles
```

Both are ignored by git, so they only exist in your local/USB copy. The folder is about 1 GB with `offline/`.

### First time on the teacher PC

1. Install **Docker Desktop** for Windows and start it.
2. Open **PowerShell** in the project folder.
3. Load the offline Docker images once:

```powershell
docker load -i offline/n4-images.tar
```

4. Start everything:

```powershell
docker compose up -d
```

The first start takes roughly **2–5 minutes**:

- `build` restores `offline/maven-cache.tgz` and compiles the Maven modules.
- The three portals restore `node_modules` from `offline/*-node-modules.tgz`.
- Nacos, Redis and all services start; each service waits for its dependencies.

Check progress with:

```powershell
docker compose ps
docker compose logs -f build
```

Wait until `appointment-patient` is **healthy** and the gateway answers:

```powershell
curl http://localhost:7000/schedule/findAll
```

Then open the portals above.

### Stop

```powershell
docker compose down
```

This stops the containers. The database stays in TiDB Cloud. The Redis cache is recreated on the next start.

### After changing code

Frontends hot-reload automatically. For Java changes, rebuild and restart the backends:

```powershell
docker compose run --rm build
docker compose restart patient patient2 schedule appointment pharmacy gateway
```

## Accounts

| Role | Username | Password |
| --- | --- | --- |
| Admin | `Denji` | `Denji#1769` |
| Doctor | `dr.malik` | `Dr.malik#1769` |
| Doctor | `dr.ayesha` | `Dr.ayesha#1769` |
| Patient | `sara` | `Sara#1769` |
| Patient | `ahmed` | `Ahmed#1769` |

The demo contains 10 doctors and 8 patients. Every account follows the same pattern: capitalize the name and add `#1769`:

```text
dr.nasir   / Dr.nasir#1769      maria  / Maria#1769
dr.sharry  / Dr.sharry#1769     fatima / Fatima#1769
dr.bilal   / Dr.bilal#1769      omar   / Omar#1769
...
```

New registrations must have 8+ characters, upper case, lower case, a number and a symbol.

## Database

The live demo stores everything in **TiDB Cloud**. `.env` contains:

```text
TIDB_URL
TIDB_USERNAME
TIDB_PASSWORD
JWT_SECRET
```

The seed scripts are in `db/`:

| File | Purpose |
| --- | --- |
| `db/init.sql` | Creates the 8 tables and inserts the demo users, schedules, appointments, medicines and prescription |
| `db/reset.sql` | Drops the 8 tables |

The seed baseline has 19 users (1 admin, 10 doctors, 8 patients), 22 schedules, 19 appointments, 8 medicines and 1 prescription. The live database may have a few extra appointments/prescriptions from demo use.

To rebuild the database from scratch:

1. Run `db/reset.sql` in the TiDB SQL editor.
2. Run `db/init.sql`.
3. Flush Redis: `docker exec appointment-redis redis-cli FLUSHALL`.

> Warning: `db/reset.sql` deletes all rows in the eight application tables.

If the teacher uses their own TiDB cluster, add the teacher's public IP to the cluster allowlist and copy the credentials into `.env`.

## Offline bundle

`offline/` is ignored by git and should stay next to the project on the USB:

| File | Contents | Size |
| --- | --- | --- |
| `n4-images.tar` | Nacos, Redis, Sentinel, Maven and Node images | ~711 MB |
| `maven-cache.tgz` | Maven repository cache | ~99 MB |
| `front-node-modules.tgz` | Patient portal dependencies | ~11 MB |
| `admin-node-modules.tgz` | Admin portal dependencies | ~10 MB |
| `doctor-node-modules.tgz` | Doctor portal dependencies | ~10 MB |

If `offline/` is missing, the same `docker compose up -d` still works, but Docker and Maven/npm need internet access.

## Performance notes

TiDB is hosted in Singapore, so a database round trip is roughly **240 ms** and a fresh TLS connection can take several seconds. The project is tuned for that:

- 2 warm TiDB connections per service, 30 s keepalive, 30 s socket timeout.
- Redis caches patients, schedules, appointments, medicines, prescriptions and orders for 1 hour; writes evict affected caches.
- Batch inserts and batch medicine lookups reduce prescription/order round trips.
- Gateway retries GET requests and POST `/patient/login` when an instance is unavailable.
- Prescription and pickup-order cards update immediately with a `SAVING…` badge while the database transaction finishes.

Measured after warm-up on this machine:

| Path | Result |
| --- | --- |
| Login, warm | ~0.25 s |
| Login, first time for a user | 0.7–1.8 s |
| Schedules / appointments / prescriptions | 6–15 ms (cached) |
| Appointment detail, first call | ~2.5 s |
| 25 concurrent appointment reads | ~400 req/s, p95 ~0.1 s |
| 90-second mixed soak | 9,768 requests, 0 errors |
| Prescription card appears after click | ~30 ms |
| Pickup-order card appears after click | ~4 ms |

The **real save** still takes a few seconds because TiDB commits over the public internet. The UI stays responsive; for genuinely instant saves, run MySQL locally or use a TiDB region closer to you.

## API overview

| Method | Path | Auth |
| --- | --- | --- |
| POST | `/patient/login` | public |
| POST | `/patient/register` | public |
| GET | `/patient/find/{id}` | JWT |
| GET | `/patient/findAll` | JWT |
| GET | `/schedule/findAll` | public |
| GET | `/schedule/config` | public |
| POST | `/schedule/add` | JWT |
| POST | `/appointment/book/{patientId}/{scheduleId}` | JWT |
| POST | `/appointment/cancel/{id}` | JWT |
| GET | `/appointment/list/{patientId}` | JWT |
| GET | `/appointment/findAll` | JWT |
| POST | `/appointment/{id}/complete` | JWT (doctor/admin) |
| GET | `/pharmacy/medicines` | public |
| GET | `/pharmacy/prescriptions/{patientId}` | JWT |
| GET | `/pharmacy/prescriptions/doctor/{doctorName}` | JWT (doctor) |
| POST | `/pharmacy/prescription` | JWT (doctor) |
| POST | `/pharmacy/order` | JWT |
| GET | `/pharmacy/orders/{patientId}` | JWT |
| POST | `/appointment/ai/recommend` | JWT |

## Governance demos

| Feature | Action |
| --- | --- |
| Gateway auth | `GET /appointment/findAll` without a token → 401 |
| Load balancer | `GET /appointment/lb/port` → alternates 8071 / 8072 |
| Sentinel rate limit | More than 2 bookings/second → 429 |
| Sentinel fallback | `GET /appointment/degrade/true` → 503 fallback |
| Nacos config | `GET /schedule/config` → current booking notice |
| Cache | `docker exec appointment-redis redis-cli KEYS "*"` |

## Project structure

```text
appointment-cloud/
├── api-gateway/            Spring Cloud Gateway
├── appointment-common/     Shared entities, Result, BizException
├── service-patient/        Login, JWT, registration
├── service-schedule/       Schedules and quotas
├── service-appointment/    Booking, Feign, Sentinel, AI
├── service-pharmacy/       Medicines, prescriptions, orders
├── front-end/              Patient portal (5173)
├── admin-portal/           Admin console (5174)
├── doctor-portal/          Doctor console (5175)
├── shared/                 Shared Vue components and CSS
├── db/                     init.sql, reset.sql
├── offline/                USB-only Docker/node/Maven bundles (gitignored)
├── docker-compose.yml      Whole stack
├── .env.example            Template for credentials
└── .env                    Real credentials (gitignored)
```

## GitHub

Tracked: source code, `db/*.sql`, `docker-compose.yml`, `.env.example`, `README.md`.
Ignored: `.env`, `offline/`, `logs/`, `node_modules/`, `dist/`, `target/`, editor files.

```bash
git add .
git commit -m "Prepare clinic demo for GitHub"
git remote add origin <your-repository-url>
git push -u origin main
```

After cloning on another machine, create `.env` from `.env.example`, add the database credentials, then run `docker compose up -d`.

## Troubleshooting

**Docker says a port is already in use**

```powershell
docker compose down --remove-orphans
```

Close other apps using 5173–5175, 7000, 8071, 8072, 8081, 8091, 8092, 8848 or 8858, then start again.

**Build failed**

```powershell
docker compose logs build
```

If `offline/maven-cache.tgz` is missing, connect to the internet and run `docker compose up -d` again.

**A service is unhealthy**

```powershell
docker compose ps
docker compose logs --tail=100 patient
docker compose restart patient
```

Nacos can take 30–60 seconds to become ready on the first start.

**Database connection errors**

- Check `TIDB_URL`, `TIDB_USERNAME`, `TIDB_PASSWORD` in `.env`.
- Add the current public IP to the TiDB Cloud allowlist.
- Turn off VPN/proxy tools that change DNS or route traffic (for example FlClash).
- Check that the `.env` file is in the project root.

**Login works but a page shows 0 briefly**

The first uncached request after a restart can take a few seconds on the remote TiDB link. Wait a moment or refresh once; caches then serve the page in milliseconds.

**Doctor cannot sign in on 5174 or 5173**

That is intentional. Doctors must use http://localhost:5175.
