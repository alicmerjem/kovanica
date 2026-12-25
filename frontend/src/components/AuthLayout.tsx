import type { ReactNode } from 'react'
import { Guilloche } from './Guilloche'

export function AuthLayout({ children }: { children: ReactNode }) {
    return (
        <div className="grid min-h-screen lg:grid-cols-2">
            <main className="flex flex-col justify-center px-6 py-12 sm:px-12 lg:px-20">
                <p className="mb-16 text-xl font-extrabold [font-stretch:125%]">Kovanica</p>
                <div className="w-full max-w-sm">{children}</div>
            </main>

            <aside className="relative hidden overflow-hidden bg-ink text-brass lg:block">
                <Guilloche className="absolute inset-0 h-full w-full opacity-50" />
                <p className="absolute bottom-12 left-12 max-w-xs text-lg text-paper/85">
                    Your accounts in marks, euros and dollars, in one place.
                </p>
            </aside>
        </div>
    )
}