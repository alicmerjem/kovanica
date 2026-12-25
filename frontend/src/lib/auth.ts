import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { useNavigate } from 'react-router'
import { api } from './api'
import { clearToken, getToken, setToken } from './token'
import type { AuthResponse, User } from './types'

export type LoginInput = { email: string; password: string }
export type RegisterInput = LoginInput & { firstName: string; lastName: string }

export function useCurrentUser() {
    return useQuery({
        queryKey: ['me'],
        queryFn: () => api<User>('/users/me'),
        enabled: getToken() !== null,
    })
}

export function useLogin() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: (input: LoginInput) =>
            api<AuthResponse>('/auth/login', { method: 'POST', body: JSON.stringify(input) }),
        onSuccess: (data) => {
            setToken(data.accessToken)
            queryClient.clear()
        },
    })
}

export function useRegister() {
    return useMutation({
        mutationFn: (input: RegisterInput) =>
            api<User>('/auth/register', { method: 'POST', body: JSON.stringify(input) }),
    })
}

export function useLogout() {
    const queryClient = useQueryClient()
    const navigate = useNavigate()
    return () => {
        clearToken()
        queryClient.clear()
        navigate('/login', { replace: true })
    }
}