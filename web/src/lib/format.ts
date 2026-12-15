const BRL_PREFIX = 'R$\u00a0'

function addOne(digits: string): string {
  const chars = digits.split('')
  let i = chars.length - 1
  while (i >= 0) {
    if (chars[i] !== '9') {
      chars[i] = String(Number(chars[i]) + 1)
      return chars.join('')
    }
    chars[i] = '0'
    i -= 1
  }
  return `1${chars.join('')}`
}

export function formatBrl(amount: string | number): string {
  const raw = typeof amount === 'number' ? amount.toFixed(4) : amount.trim()
  const match = raw.match(/^([+-]?)(\d+)(?:\.(\d+))?$/)
  if (!match) return `${BRL_PREFIX}${raw}`

  let integer = match[2].replace(/^0+(?=\d)/, '')
  const fraction = match[3] ?? ''
  let cents = `${fraction}00`.slice(0, 2)
  if (fraction.length > 2 && fraction[2] >= '5') {
    const bumped = Number(cents) + 1
    if (bumped === 100) {
      cents = '00'
      integer = addOne(integer)
    } else {
      cents = String(bumped).padStart(2, '0')
    }
  }

  const negative = match[1] === '-' && !(integer === '0' && cents === '00')
  const grouped = integer.replace(/\B(?=(\d{3})+(?!\d))/g, '.')
  return `${negative ? '-' : ''}${BRL_PREFIX}${grouped},${cents}`
}

export function parseMoney(input: string): string {
  const value = input.trim()
  if (!value) return '0'
  const decimalSeparator = value.lastIndexOf(',') > value.lastIndexOf('.') ? ',' : '.'
  const groupingSeparator = decimalSeparator === ',' ? /\./g : /,/g
  const normalized = value.replace(groupingSeparator, '').replace(decimalSeparator, '.')
  if (!/^-?\d+(\.\d{1,4})?$/.test(normalized)) throw new Error('Informe um valor válido.')
  return normalized
}

export function monthLabel(month: string): string {
  const [y, m] = month.split('-').map(Number)
  const date = new Date(Date.UTC(y, m - 1, 1))
  const label = new Intl.DateTimeFormat('pt-BR', { month: 'long', year: 'numeric', timeZone: 'UTC' }).format(date)
  return label.charAt(0).toUpperCase() + label.slice(1)
}

export function currentMonthSaoPaulo(): string {
  const parts = new Intl.DateTimeFormat('en-CA', { timeZone: 'America/Sao_Paulo', year: 'numeric', month: '2-digit' }).formatToParts(new Date())
  const year = parts.find(p => p.type === 'year')?.value ?? '2026'
  const month = parts.find(p => p.type === 'month')?.value ?? '01'
  return `${year}-${month}`
}

export function shiftMonth(month: string, delta: number): string {
  const [y, m] = month.split('-').map(Number)
  const d = new Date(Date.UTC(y, m - 1 + delta, 1))
  return `${d.getUTCFullYear()}-${String(d.getUTCMonth() + 1).padStart(2, '0')}`
}

export function formatDate(iso: string): string {
  const [y, m, d] = iso.split('-').map(Number)
  return new Intl.DateTimeFormat('pt-BR', { timeZone: 'UTC', day: '2-digit', month: '2-digit', year: 'numeric' }).format(new Date(Date.UTC(y, m - 1, d)))
}
