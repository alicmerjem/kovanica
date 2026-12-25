import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { AuthLayout } from '../components/AuthLayout'
import { Button } from '../components/Button'
import { TextField } from '../components/TextField'
import { ApiError } from '../lib/api'
import { useLogin } from '../lib/auth'
import { getToken } from '../lib/token'

export function LoginPage() {
    const navigate = useNavigate()
    const login = useLogin()
    const [email, setEmail] = useState('')
    const [password, setPassword] = useState('')

    if (getToken()) {
        return <Navigate to="/" replace />
    }

    function handleSubmit(event: FormEvent) {
        event.preventDefault()
        login.mutate({ email, password }, { onSuccess: () => navigate('/', { replace: true }) })
    }

    const error = login.error instanceof ApiError ? login.error : null
    const hasFieldErrors = error !== null && Object.keys(error.fieldErrors).length > 0

    return (
        <AuthLayout>
            <h1 className="text-3xl font-bold">Log in</h1>
            <p className="mt-2 text-nickel">Use the email and password you registered with.</p>

            <form onSubmit={handleSubmit} noValidate className="mt-8 space-y-5">
                <TextField
                    label="Email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    value={email}
                    onChange={(e) => setEmail(e.target.value)}
                    error={error?.fieldErrors.email}
                />
                <TextField
                    label="Password"
                    name="password"
                    type="password"
                    autoComplete="current-password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    error={error?.fieldErrors.password}
                />

                {error && !hasFieldErrors && (
                    <p role="alert" className="text-sm text-debit">
                        {error.message}
                    </p>
                )}

                <Button type="submit" disabled={login.isPending} className="w-full">
                    {login.isPending ? 'Logging in…' : 'Log in'}
                </Button>
            </form>

            <p className="mt-6 text-sm text-nickel">
                No account yet?{' '}
                <Link to="/register" className="font-semibold text-ink underline underline-offset-4">
                    Create one
                </Link>
            </p>
        </AuthLayout>
    )
}