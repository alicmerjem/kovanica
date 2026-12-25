import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query'
import { api } from './api'
import type { Account, Currency } from './types'

export function useAccounts() {
    return useQuery({
        queryKey: ['accounts'],
        queryFn: () => api<Account[]>('/accounts'),
    })
}

export function useOpenAccount() {
    const queryClient = useQueryClient()
    return useMutation({
        mutationFn: (currency: Currency) =>
            api<Account>('/accounts', { method: 'POST', body: JSON.stringify({ currency }) }),
        onSuccess: () => queryClient.invalidateQueries({ queryKey: ['accounts'] }),
    })
}