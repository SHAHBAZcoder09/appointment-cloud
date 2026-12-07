# Spec: Minimal pharmacist workflow

## Objective

Add a pharmacist review step and stock reservation to the pharmacy flow, with a dedicated pharmacist portal at `:5176`. A prescription must be approved before a patient can order it. Stock is reserved when the order is created and deducted only when the pharmacist dispenses it.

## Workflow

```text
Doctor issues prescription (RECEIVED)
        |
        v
Pharmacist reviews (APPROVED / REJECTED)
        |                                  \
        |                                   v
        |                       Doctor edits and resubmits rejected Rx (RECEIVED)
        v
Patient orders approved prescription (order RESERVED, stock reserved)
        |
        v
Pharmacist marks READY
        |
        v
Pharmacist dispenses (stock deducted, reservation released, order DISPENSED)
```

A visit has at most one active prescription (anything other than `REJECTED`). A rejected prescription can be edited by its doctor and resubmitted while no other active prescription exists for that visit. Cancelling a RESERVED or READY order releases the reservation. A rejected prescription cannot be ordered. A dispensed order cannot be changed.

## Statuses

- Prescription: `RECEIVED`, `APPROVED`, `REJECTED`, `ORDERED`, `DISPENSED`.
- Order: `RESERVED`, `READY`, `DISPENSED`, `CANCELLED`.

## Roles

- `PHARMACIST`: review prescriptions, mark orders ready, dispense, cancel reservations.
- `ADMIN`: existing admin access, including pharmacy views.
- `DOCTOR`: issue prescriptions; see review status.
- `PATIENT`: order only `APPROVED` prescriptions; see status.

## Data

- `t_medicine.reserved_stock INT NOT NULL DEFAULT 0`.
- `t_prescription.reject_reason VARCHAR(255)`.
- `t_prescription_item` dosage fields: `dose_amount`, `dose_unit`, `times_per_day`, `duration_days`; `dosage` remains as a legacy text fallback.
- Prescription default status `RECEIVED`; order default status `RESERVED`.
- Seed a pharmacist account: `pharmacist / Pharmacist#1769`.
- Clean database reset is allowed.

## API additions

| Method | Path | Access |
|---|---|---|
| POST | `/pharmacy/prescription/{id}/review?decision=APPROVED|REJECTED&reason=...` | PHARMACIST |
| PUT | `/pharmacy/prescription/{id}` (resubmit rejected) | DOCTOR |
| GET | `/pharmacy/prescriptions/all` | ADMIN or PHARMACIST |
| GET | `/pharmacy/orders` | ADMIN or PHARMACIST |
| POST | `/pharmacy/order/{id}/status?value=READY|DISPENSED|CANCELLED` | ADMIN or PHARMACIST |

## UI

- New `pharmacist-portal` at `:5176` with sign-in restricted to `PHARMACIST`.
- Review queue: patient, doctor, items, dosage, status, approve/reject.
- Order queue: reserve/ready/dispense/cancel actions.
- Patient pharmacy: order only approved prescriptions and display status/rejection reason.
- Doctor console: multi-medicine form with dose, times/day, duration and quantity; one active Rx per visit; edit and resubmit rejected prescriptions.
- Admin pharmacy: display the new statuses and actions.
- All four portals auto-refresh every 15 seconds and when the tab regains focus; patient and doctor also have a manual Refresh button.

## Verification

- Maven tests pass.
- Targeted service tests cover review, reservation, dispense and cancel.
- API checks cover role rejection, approved-only ordering, reservation, dispense and stock values.
- All four portals load; current stack stays healthy.

## Boundaries

- Always: keep existing APIs and patient/doctor/admin access working.
- Ask first: adding new external services, payment, insurance, batch tracking.
- Never: push to GitHub without explicit approval.
