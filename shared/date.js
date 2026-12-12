function pad(n) {
  return String(n).padStart(2, '0')
}

function format(d) {
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

export function todayString() {
  return format(new Date())
}

export function tomorrowString() {
  const d = new Date()
  d.setDate(d.getDate() + 1)
  return format(d)
}
