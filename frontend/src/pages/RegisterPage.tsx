import { useState, type FormEvent } from 'react'
import { Link, Navigate, useNavigate } from 'react-router'
import { AuthLayout } from '../components/AuthLayout'
import { Button } from '../components/Button'
import { TextField } from '../components/TextField'
import { ApiError } from '../lib/api'
import { useLogin, useRegister, type RegisterInput } from '../lib/auth'
import { getToken } from '../lib/token'

const emptyForm: RegisterInput = { firstName: '', lastName: '', email: '', password: '' }

export function RegisterPage() {
    const navigate = useNavigate()
    const register = useRegister()
    const login = useLogin()
    const [form, setForm] = useState<RegisterInput>(emptyForm)

    if (getToken()) {
        return <Navigate to="/" replace />
    }

    function update(field: keyof RegisterInput, value: string) {
        setForm((current) => ({ ...current, [field]: value }))
    }

    function handleSubmit(event: FormEvent) {
        event.preventDefault()
        register.mutate(form, {
            onSuccess: () => {
                login.mutate(
                    { email: form.email, password: form.password },
                    { onSuccess: () => navigate('/', { replace: true }) },
                )
            },
        })
    }

    const error = register.error instanceof ApiError ? register.error : null
    const fieldErrors = error?.fieldErrors ?? {}
    const hasFieldErrors = Object.keys(fieldErrors).length > 0
    const isPending = register.isPending || login.isPending

    return (
        <AuthLayout>
            <h1 className="text-3xl font-bold">Create your account</h1>
            <p className="mt-2 text-nickel">You can open accounts in KM, euros and dollars once you're in.</p>

            <form onSubmit={handleSubmit} noValidate className="mt-8 space-y-5">
                <div className="grid gap-5 sm:grid-cols-2">
                    <TextField
                        label="First name"
                        name="firstName"
                        autoComplete="given-name"
                        value={form.firstName}
                        onChange={(e) => update('firstName', e.target.value)}
                        error={fieldErrors.firstName}
                    />
                    <TextField
                        label="Last name"
                        name="lastName"
                        autoComplete="family-name"
                        value={form.lastName}
                        onChange={(e) => update('lastName', e.target.value)}
                        error={fieldErrors.lastName}
                    />
                </div>
                <TextField
                    label="Email"
                    name="email"
                    type="email"
                    autoComplete="email"
                    value={form.email}
                    onChange={(e) => update('email', e.target.value)}
                    error={fieldErrors.email}
                />
                <TextField
                    label="Password"
                    name="password"
                    type="password"
                    autoComplete="new-password"
                    value={form.password}
                    onChange={(e) => update('password', e.target.value)}
                    error={fieldErrors.password}
                />
                <p className="-mt-3 text-sm text-nickel">At least 8 characters.</p>

                {error && !hasFieldErrors && (
                    <p role="alert" className="text-sm text-debit">
                        {error.message}
                    </p>
                )}

                <Button type="submit" disabled={isPending} className="w-full">
                    {isPending ? 'Creating account…' : 'Create account'}
                </Button>
            </form>

            <p className="mt-6 text-sm text-nickel">
                Already have an account?{' '}
                <Link to="/login" className="font-semibold text-ink underline underline-offset-4">
                    Log in
                </Link>
            </p>
        </AuthLayout>
    )
}