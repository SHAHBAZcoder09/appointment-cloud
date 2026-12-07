# N4 Clinic

N4 Clinic is a cloud-based appointment system built with Spring Cloud Alibaba and Vue 3. Four portals serve patients, clinic staff, doctors and pharmacists, with a shared pharmacy workflow for prescriptions and pickup orders. TiDB Cloud stores the data, Nacos handles service discovery and live configuration, Redis caches read paths, and Sentinel protects booking and pharmacy writes.

## Portals

| Portal | Address | Purpose |
| --- | --- | --- |
| Patient | `http://localhost:5173` | Registration, doctor schedules, bookings, receipts, prescriptions and pickup orders |
| Admin | `http://localhost:5174` | All bookings, specialist schedules, pharmacy inventory and governance tests |
| Doctor | `http://localhost:5175` | A doctor's own appointments, visit completion and prescriptions |
| Pharmacist | `http://localhost:5176` | Prescription review, rejection, order preparation and dispensing |
| API Gateway | `http://localhost:7000` | Single entry point for every portal request |

## Services

| Module | Port | Responsibility |
| --- | --- | --- |
| `api-gateway` | 7000 | Routing, CORS, JWT validation and instance retries |
| `service-patient` | 8071 / 8072 | Login, registration, JWT and password hashing |
| `service-schedule` | 8081 | Doctor schedules, quotas and the Nacos booking switch |
| `service-appointment` | 8091 | Booking, cancellation, Feign calls, Sentinel and AI triage |
| `service-pharmacy` | 8092 | Medicines, prescriptions, stock and pickup orders |
| `front-end` | 5173 | Patient portal |
| `admin-portal` | 5174 | Admin console |
| `doctor-portal` | 5175 | Doctor console |
| `pharmacist-portal` | 5176 | Pharmacist review and dispensing console |

## How it works

Browser requests enter the API Gateway. The gateway validates the JWT and routes by path to a service registered in Nacos. service-appointment calls service-patient and service-schedule through OpenFeign; service-pharmacy calls service-appointment before accepting a prescription.

### Appointment booking

A booking verifies that the patient exists, blocks a second active booking for the same schedule, and asks service-schedule to deduct one slot. The appointment is stored as `BOOKED`. Cancelling changes it to `CANCELLED` and releases the slot.

### Doctor visit and prescription

A doctor sees only appointments whose schedule belongs to that doctor. Completing a visit sets it to `COMPLETED`. A prescription is accepted only for a completed visit owned by the same doctor, and service-pharmacy stores the prescription with its medicine items.

### Pharmacy pickup

A prescription starts as `RECEIVED`. A pharmacist reviews it and sets `APPROVED` or `REJECTED`. Ordering an approved prescription reserves stock and creates a `RESERVED` pickup order. The pharmacist marks it `READY`, then `DISPENSED`; stock is deducted only at dispensing. Cancelling before dispensing releases the reservation. A rejected prescription cannot be ordered.

## Technology

| Layer | Technology |
| --- | --- |
| Runtime | JDK 17, Spring Boot 3.0.2, Spring Cloud 2022.0.0, Spring Cloud Alibaba 2022.0.0.0 |
| Discovery and config | Nacos 2.3.2 |
| Service calls | OpenFeign and Spring Cloud LoadBalancer |
| Resilience | Sentinel 1.8.6 |
| Cache | Redis 7 with Spring Cache |
| Database | TiDB Cloud and MyBatis-Plus 3.5.3.1 |
| Security | HMAC-SHA256 JWT and PBKDF2-HMAC-SHA256 passwords |
| Frontend | Vue 3 and Vite |
| Packaging | Docker Compose |
| AI | DeepSeek Chat API with a rule-based fallback |

## Data

The TiDB database `appointment_db` has eight tables:

| Table | Contents |
| --- | --- |
| `t_patient` | Accounts and roles |
| `t_schedule` | Doctor shifts and remaining quota |
| `t_appointment` | Booking records |
| `t_medicine` | Pharmacy inventory |
| `t_prescription` | Doctor-issued prescriptions |
| `t_prescription_item` | Medicines inside a prescription |
| `t_pharmacy_order` | Pickup orders |
| `t_order_item` | Medicines inside an order |

## Roles and security

`ADMIN`, `DOCTOR` and `PATIENT` accounts have separate portals and permissions. The gateway validates every token and forwards the user role and display name to downstream services. Doctor writes are validated again against the appointment owner.

Passwords use PBKDF2-HMAC-SHA256 with 120,000 iterations and a random 16-byte salt. New passwords need at least eight characters with upper case, lower case, a number and a special character. Registration always creates a `PATIENT` account.

## Accounts

| Role | Username | Password |
| --- | --- | --- |
| Admin | `Denji` | `Denji#1769` |
| Doctor | `dr.malik` | `Dr.malik#1769` |
| Doctor | `dr.ayesha` | `Dr.ayesha#1769` |
| Pharmacist | `pharmacist` | `Pharmacist#1769` |
| Patient | `sara` | `Sara#1769` |
| Patient | `ahmed` | `Ahmed#1769` |

The demo has 10 doctors, 8 patients and one pharmacist. Other accounts follow the same pattern: capitalize the name and add `#1769`, for example `dr.nasir` / `Dr.nasir#1769`.

## Architecture notes

The project is packaged as one Docker Compose environment: a one-shot Maven build, Nacos, Redis, Sentinel, five Spring services and four Vite portals. The build uses the local Maven cache, and the portals use their bundled `node_modules` when present.

TiDB is hosted in Singapore, so database round trips are slower than local reads. The services keep warm connections, cache list data in Redis and use optimistic UI updates for prescriptions and orders. Those choices keep the portals responsive while the remote transaction finishes.
