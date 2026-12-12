// One status vocabulary for every portal. The returned class is applied next
// to `status-pill` or `pharm-status`, and theme.css maps it to a colour.

export function appointmentStatusClass(status) {
  if (status === 'COMPLETED') return 'completed'
  if (status === 'CANCELLED') return 'cancelled'
  return 'booked'
}

export function prescriptionStatusClass(status) {
  if (status === 'APPROVED') return 'approved'
  if (status === 'ORDERED') return 'ordered'
  if (status === 'DISPENSED') return 'dispensed'
  if (status === 'REJECTED') return 'cancelled'
  return 'pending'
}

export function orderStatusClass(status) {
  if (status === 'CANCELLED') return 'cancelled'
  if (status === 'RESERVED') return 'reserved'
  if (status === 'READY') return 'ready'
  if (status === 'DISPENSED') return 'collected'
  return 'pending'
}

export function prescriptionTimeline(p) {
  const step = ['RECEIVED', 'APPROVED', 'ORDERED', 'DISPENSED'].indexOf(p.status)
  return step === -1 ? 0 : step
}

export function orderTimeline(o) {
  const step = ['RESERVED', 'READY', 'DISPENSED'].indexOf(o.status)
  return step === -1 ? 0 : step
}
