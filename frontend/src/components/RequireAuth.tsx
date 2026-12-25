import { Navigate, Outlet } from 'react-router'
import { getToken } from '../lib/token'

export function RequireAuth() {
    if (!getToken()) {
        return <Navigate to="/login" replace />
    }
    return <Outlet />
}