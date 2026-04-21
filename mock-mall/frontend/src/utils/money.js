export function formatYuan(cents) {
  if (cents == null || Number.isNaN(cents)) return '—'
  return (cents / 100).toLocaleString('zh-CN', {
    style: 'currency',
    currency: 'CNY',
    minimumFractionDigits: 2,
  })
}
