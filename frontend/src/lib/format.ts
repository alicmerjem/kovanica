import type { Currency } from './types'

export function formatMoney(amount: number, currency: Currency): string {
    return new Intl.NumberFormat('bs-BA', { style: 'currency', currency }).format(amount)
}

export function formatAccountNumber(accountNumber: string): string {
    return accountNumber.replace(/(.{4})/g, '$1 ').trim()
}