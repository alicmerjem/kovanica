import { useState, type FormEvent } from 'react'
import { Button } from '../components/Button'
import { Guilloche } from '../components/Guilloche'
import { useAccounts, useOpenAccount } from '../lib/accounts'
import { useCurrentUser, useLogout } from '../lib/auth'
import { formatAccountNumber, formatMoney } from '../lib/format'
import type { Account, Currency } from '../lib/types'

export function DashboardPage() {
    const user = useCurrentUser()
    const accounts = useAccounts()
    const logout = useLogout()

    return (
        <div className="min-h-screen">
            <header className="border-b border-rule">
                <div className="mx-auto flex max-w-4xl items-center justify-between px-6 py-5">
                    <p className="text-xl font-extrabold [font-stretch:125%]">Kovanica</p>
                    <div className="flex items-center gap-6 text-sm">
                        {user.data && (
                            <span className="text-nickel">
                {user.data.firstName} {user.data.lastName}
              </span>
                        )}
                        <button onClick={logout} className="font-semibold underline-offset-4 hover:underline">
                            Log out
                        </button>
                    </div>
                </div>
            </header>

            <main className="mx-auto max-w-4xl px-6 py-12">
                {accounts.isPending && <p className="text-nickel">Loading your accounts…</p>}

                {accounts.isError && (
                    <p role="alert" className="text-debit">
                        Your accounts couldn't be loaded. Refresh the page to try again.
                    </p>
                )}

                {accounts.isSuccess && (
                    <>
                        <BalanceHero accounts={accounts.data} />
                        <AccountsLedger accounts={accounts.data} />
                    </>
                )}
            </main>
        </div>
    )
}

function sumByCurrency(accounts: Account[]): Partial<Record<Currency, number>> {
    return accounts.reduce<Partial<Record<Currency, number>>>((totals, account) => {
        totals[account.currency] = (totals[account.currency] ?? 0) + account.balance
        return totals
    }, {})
}

function BalanceHero({ accounts }: { accounts: Account[] }) {
    const totals = sumByCurrency(accounts)
    const otherCurrencies = (['EUR', 'USD'] as const).filter((c) => totals[c] !== undefined)

    return (
        <section className="relative overflow-hidden border-b border-rule pb-12">
            <Guilloche
                lines={18}
                className="pointer-events-none absolute -right-24 top-0 h-full w-2/3 text-brass opacity-40"
            />
            <div className="relative">
                <p className="text-nickel">Total in marks</p>
                <p className="mt-2 text-5xl font-extrabold tabular-nums [font-stretch:125%] sm:text-7xl">
                    {formatMoney(totals.BAM ?? 0, 'BAM')}
                </p>
                {otherCurrencies.length > 0 && (
                    <p className="mt-3 text-nickel">
                        Plus {otherCurrencies.map((c) => formatMoney(totals[c] ?? 0, c)).join(' and ')} in
                        other currencies
                    </p>
                )}
            </div>
        </section>
    )
}

function AccountsLedger({ accounts }: { accounts: Account[] }) {
    return (
        <section className="mt-12">
            <div className="flex flex-wrap items-end justify-between gap-4">
                <h2 className="text-xl font-bold">Your accounts</h2>
                <OpenAccountForm />
            </div>

            {accounts.length === 0 ? (
                <p className="mt-6 text-nickel">No accounts yet. Open your first one to get started.</p>
            ) : (
                <ul className="mt-6 border-t border-rule">
                    {accounts.map((account) => (
                        <li
                            key={account.id}
                            className="grid grid-cols-[3.5rem_1fr_auto] items-baseline gap-4 border-b border-rule py-4"
                        >
                            <span className="font-semibold">{account.currency}</span>
                            <span className="tabular-nums text-nickel">
                {formatAccountNumber(account.accountNumber)}
              </span>
                            <span className="text-right text-lg font-semibold tabular-nums">
                {formatMoney(account.balance, account.currency)}
              </span>
                        </li>
                    ))}
                </ul>
            )}
        </section>
    )
}

function OpenAccountForm() {
    const [currency, setCurrency] = useState<Currency>('BAM')
    const openAccount = useOpenAccount()

    function handleSubmit(event: FormEvent) {
        event.preventDefault()
        openAccount.mutate(currency)
    }

    return (
        <div className="flex flex-col items-end gap-1">
            <form onSubmit={handleSubmit} className="flex items-center gap-2">
                <label htmlFor="currency" className="sr-only">
                    Currency
                </label>
                <select
                    id="currency"
                    value={currency}
                    onChange={(e) => setCurrency(e.target.value as Currency)}
                    className="rounded-[2px] border border-rule bg-white px-3 py-2.5 text-sm"
                >
                    <option value="BAM">Marks (KM)</option>
                    <option value="EUR">Euros</option>
                    <option value="USD">US dollars</option>
                </select>
                <Button type="submit" variant="secondary" disabled={openAccount.isPending}>
                    {openAccount.isPending ? 'Opening…' : 'Open account'}
                </Button>
            </form>
            {openAccount.isError && (
                <p role="alert" className="text-sm text-debit">
                    The account couldn't be opened. Try again.
                </p>
            )}
        </div>
    )
}