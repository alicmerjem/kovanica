import type { ButtonHTMLAttributes } from 'react'

type Props = ButtonHTMLAttributes<HTMLButtonElement> & {
    variant?: 'primary' | 'secondary'
}

export function Button({ variant = 'primary', className = '', ...props }: Props) {
    const variants = {
        primary: 'bg-ink text-paper hover:bg-ink-strong',
        secondary: 'border border-ink text-ink hover:bg-ink/5',
    }

    return (
        <button
            className={`inline-flex items-center justify-center rounded-[2px] px-4 py-2.5 text-sm font-semibold disabled:cursor-not-allowed disabled:opacity-60 ${variants[variant]} ${className}`}
            {...props}
        />
    )
}