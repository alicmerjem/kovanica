import type { InputHTMLAttributes } from 'react'

type Props = InputHTMLAttributes<HTMLInputElement> & {
    label: string
    error?: string
}

export function TextField({ label, error, id, ...props }: Props) {
    const inputId = id ?? props.name
    const errorId = `${inputId}-error`

    return (
        <div>
            <label htmlFor={inputId} className="block text-sm font-medium">
        {label}
        </label>
        <input
    id={inputId}
    aria-invalid={error ? true : undefined}
    aria-describedby={error ? errorId : undefined}
    className="mt-1.5 block w-full rounded-[2px] border border-rule bg-white px-3 py-2.5 text-ink placeholder:text-nickel focus:border-ink aria-[invalid=true]:border-debit"
    {...props}
    />
    {error && (
        <p id={errorId} className="mt-1.5 text-sm text-debit">
        {error}
        </p>
    )}
    </div>
)
}