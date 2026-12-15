import { describe, expect, it } from 'vitest'
import { formatBrl, formatDate, monthLabel, parseMoney, shiftMonth } from '../src/lib/format'

describe('format', () => {
  it('formats BRL from decimal strings', () => {
    expect(formatBrl('1234.56')).toContain('R$')
    expect(formatBrl('1234.56')).toMatch(/1\.234,56/)
    expect(formatBrl('0.0000')).toMatch(/0,00/)
  })

  it('formats exact large and negative amounts without floating point loss', () => {
    expect(formatBrl('9007199254740993.45')).toBe('R$\u00a09.007.199.254.740.993,45')
    expect(formatBrl('-89.905')).toBe('-R$\u00a089,91')
    expect(formatBrl('-0.001')).toBe('R$\u00a00,00')
  })

  it('parses comma, dot, and grouped decimal input without corrupting cents', () => {
    expect(parseMoney('1500,00')).toBe('1500.00')
    expect(parseMoney('1.500,00')).toBe('1500.00')
    expect(parseMoney('89.90')).toBe('89.90')
    expect(parseMoney('1,234.56')).toBe('1234.56')
    expect(parseMoney('0,50')).toBe('0.50')
    expect(() => parseMoney('abc')).toThrow('Informe um valor válido.')
  })

  it('formats month labels in pt-BR', () => {
    expect(monthLabel('2026-05')).toBe('Maio de 2026')
  })

  it('shifts months across year boundaries', () => {
    expect(shiftMonth('2026-01', -1)).toBe('2025-12')
    expect(shiftMonth('2026-12', 1)).toBe('2027-01')
  })

  it('formats ISO dates for display', () => {
    expect(formatDate('2026-05-03')).toBe('03/05/2026')
  })
})
