# N4 Clinic Appointment System

**Group N4** — SHAHBAZ AHMAD (`231091003`), RAHMAN MALIK ABDUL (`231091004`), SHAKEEL MUHAMMAD (`231091023`)

## Stack

| Component | Version |
| --- | --- |
| JDK | 17 |
| Maven | 3.9.6 |
| Spring Boot | 3.0.2 |
| Spring Cloud | 2022.0.0 |
| Spring Cloud Alibaba | 2022.0.0.0 |
| MyBatis-Plus | 3.5.3.1 |
| Nacos | 2.3.2 |
| Sentinel Dashboard | 1.8.6 |
| Redis | 7 |
| Vue | 3.4 |
| Vite | 5 |
| Database | TiDB Cloud (MySQL protocol) |

## Modules

| Module | Role | Port |
| --- | --- | --- |
| `appointment-common` | Shared entities and `Result` / `BizException` | — |
| `service-patient` | Login, JWT, registration, Redis cache | 8071 / 8072 |
| `service-schedule` | Doctor schedules, quota, cache, Nacos config | 8081 |
| `service-appointment` | Booking flow, OpenFeign, LoadBalancer, Sentinel, DeepSeek | 8091 |
| `service-pharmacy` | Medicines, doctor prescriptions, pharmacy orders, stock | 8092 |
| `api-gateway` | Routing, CORS, JWT filter | 7000 |
| `front-end` | Patient portal | 5173 |
| `admin-portal` | Admin console | 5174 |
| `doctor-portal` | Doctor console | 5175 |

## Run

### 1. Infrastructure

```bash
docker compose up -d
```

| Service | Address | Credentials |
| --- | --- | --- |
| Nacos | http://localhost:8848/nacos | nacos / nacos |
| Sentinel | http://localhost:8858 | sentinel / sentinel |
| Redis | localhost:6379 | — |

### 2. Database

Run `db/init.sql` on the TiDB Cloud cluster.

### 3. Nacos config

Data ID `service-schedule.yml`, group `DEFAULT_GROUP`, format YAML:

```yaml
booking:
  open: true
  notice: "Clinic booking is OPEN!"
```

### 4. Backend

```bash
docker exec -it appointment-backend bash
cd /workspace
mvn -DskipTests install
```

Four terminals:

```bash
cd /workspace/service-patient     && mvn spring-boot:run
cd /workspace/service-schedule    && mvn spring-boot:run
cd /workspace/service-appointment && mvn spring-boot:run
cd /workspace/api-gateway         && mvn spring-boot:run
```

Second patient instance (LoadBalancer demo):

```bash
cd /workspace/service-patient && mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8072
```

### 5. Frontend

```bash
docker exec -it appointment-frontend sh
cd /workspace/front-end    && npm install && npm run dev
cd /workspace/admin-portal && npm install && npm run dev
cd /workspace/doctor-portal && npm install && npm run dev
```

- Patient portal: http://localhost:5173
- Admin console: http://localhost:5174
- Doctor portal: http://localhost:5175

## Environment

`.env` in the project root:

| Variable | Value |
| --- | --- |
| `TIDB_URL` | TiDB Cloud JDBC URL |
| `TIDB_USERNAME` | TiDB Cloud user |
| `TIDB_PASSWORD` | TiDB Cloud password |
| `DEEPSEEK_API_KEY` | DeepSeek API key |
| `NACOS_ADDR` | `nacos:8848` |
| `SENTINEL_DASHBOARD` | `sentinel:8858` |
| `REDIS_HOST` | `redis` |
| `REDIS_PORT` | `6379` |

## Accounts

| Role | Username | Password |
| --- | --- | --- |
| Admin | `Denji` | `Denji#1769` |
| Doctor | `dr.malik` | `Dr.malik#1769` |
| Doctor | `dr.ayesha` | `Dr.ayesha#1769` |
| Patient | `sara` | `Sara#1769` |
| Patient | `ahmed` | `Ahmed#1769` |
| New patient | self-registration | must pass the strength policy |

The seed contains 10 doctors and 8 patients. Every demo account follows the same pattern: capitalize the name and append `#1769` (for example `dr.nasir` / `Dr.nasir#1769`, `maria` / `Maria#1769`). Passwords are stored as PBKDF2 hashes; new passwords need 8+ characters with upper case, lower case, a number and a symbol.

## Endpoints

| Method | Path | Auth |
| --- | --- | --- |
| POST | `/patient/login` | public |
| POST | `/patient/register` | public |
| GET | `/patient/find/{id}` | JWT |
| GET | `/schedule/findAll` | public |
| GET | `/schedule/config` | public |
| POST | `/schedule/add` | JWT |
| POST | `/appointment/book/{patientId}/{scheduleId}` | JWT |
| POST | `/appointment/cancel/{id}` | JWT |
| GET | `/appointment/list/{patientId}` | JWT |
| GET | `/appointment/findAll` | JWT |
| POST | `/appointment/ai/recommend` | JWT |

## Governance demos

| Feature | Action |
| --- | --- |
| Gateway auth | `GET /appointment/findAll` without `Authorization` → 401 |
| LoadBalancer | `GET /appointment/lb/port` → alternates 8071 / 8072 |
| Sentinel rate limit | > 2 bookings/second → 429 |
| Sentinel fallback | `GET /appointment/degrade/true` → 503 |
| Nacos config | `GET /schedule/config` → `booking.open` |
| Cache | `redis-cli KEYS "*"` → `patient::1`, `schedules::all` |
