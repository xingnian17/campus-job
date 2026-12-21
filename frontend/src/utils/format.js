export const salaryUnitText = (unit) => {
  if (unit === 1) return '元/小时'
  if (unit === 3) return '元/月'
  return '元/天'
}

export const salaryText = (job) => {
  if (!job || job.salary === null || job.salary === undefined) return ''
  const num = Number(job.salary)
  const value = Number.isInteger(num) ? String(num) : num.toFixed(2)
  return `${value} ${salaryUnitText(job.salaryUnit)}`
}

export const scoreText = (score) => (score === null || score === undefined ? '' : `${Math.round(score * 100)}%`)

export const shortDateTime = (value) => (value ? String(value).replace('T', ' ').slice(0, 16) : '')