import { clearToken, getToken } from './token'

export class ApiError extends Error {
    status: number
    fieldErrors: Record<string, string>

    constructor(status: number, message: string, fieldErrors: Record<string, string> = {}) {
        super(message)
        this.status = status
        this.fieldErrors = fieldErrors
    }
}

export async function api<T>(path: string, options: RequestInit = {}): Promise<T> {
    const headers = new Headers(options.headers)
    if (options.body) {
        headers.set('Content-Type', 'application/json')
    }

    const token = getToken()
    if (token) {
        headers.set('Authorization', `Bearer ${token}`)
    }

    const response = await fetch(`/api/v1${path}`, { ...options, headers })

    if (response.status === 401 && token) {
        clearToken()
        window.location.assign('/login')
    }

    if (!response.ok) {
        const problem = await response.json().catch(() => null)
        throw new ApiError(
            response.status,
            problem?.detail ?? 'Something went wrong. Try again.',
            problem?.errors ?? {},
        )
    }

    return response.json() as Promise<T>
}