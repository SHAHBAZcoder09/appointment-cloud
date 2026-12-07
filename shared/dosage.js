const UNIT_ZH = {
  tablet: '片',
  capsule: '粒',
  tube: '支',
  bottle: '瓶',
  unit: '单位',
  ml: '毫升'
}

export function formatDosage(item, lang = 'en') {
  if (!item) return ''
  const structured = item.doseAmount != null && item.timesPerDay != null && item.durationDays != null
  if (!structured) return item.dosage || ''

  const amount = Number(item.doseAmount)
  const rawUnit = (item.doseUnit || '').trim()
  const unit = lang === 'zh' ? (UNIT_ZH[rawUnit.toLowerCase()] || rawUnit) : rawUnit
  const dose = String(amount)

  if (lang === 'zh') {
    const unitPart = unit ? ` ${unit}` : ''
    return `${dose}${unitPart} · 每日 ${item.timesPerDay} 次 · ${item.durationDays} 天`
  }
  const days = Number(item.durationDays) === 1 ? 'day' : 'days'
  const unitPart = unit ? ` ${unit}` : ''
  return `${dose}${unitPart} · ${item.timesPerDay}×/day · ${item.durationDays} ${days}`
}

export function suggestedQuantity(doseAmount, timesPerDay, durationDays) {
  const dose = Number(doseAmount)
  const times = Number(timesPerDay)
  const days = Number(durationDays)
  if (!(dose > 0) || !(times > 0) || !(days > 0)) return 1
  return Math.max(1, Math.ceil(dose * times * days))
}
