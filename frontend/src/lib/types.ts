export type Currency = 'BAM' | 'EUR' | 'USD'

export type User = {
    id: number
    email: string
    firstName: string
    lastName: string
    role: 'USER' | 'ADMIN'
}

export type AuthResponse = {
    accessToken: string
    tokenType: string
    expiresInSeconds: number
}

export type Account = {
    id: number
    accountNumber: string
    currency: Currency
    balance: number
    status: 'ACTIVE' | 'FROZEN' | 'CLOSED'
    createdAt: string
}