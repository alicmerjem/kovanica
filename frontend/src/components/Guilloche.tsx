type Props = { className?: string; lines?: number }

export function Guilloche({ className, lines = 22 }: Props) {
    const width = 600
    const height = 400

    const paths = Array.from({ length: lines }, (_, i) => {
        const phase = (i / lines) * Math.PI * 2
        const amplitude = 70 + 40 * Math.sin(phase * 2)
        let d = ''
        for (let x = 0; x <= width; x += 4) {
            const y =
                height / 2 +
                amplitude * Math.sin(x / 42 + phase) * Math.cos(x / 130 - phase / 2)
            d += `${x === 0 ? 'M' : 'L'}${x} ${y.toFixed(2)} `
        }
        return d
    })

    return (
        <svg
            viewBox={`0 0 ${width} ${height}`}
            preserveAspectRatio="none"
            className={className}
            aria-hidden="true"
        >
            {paths.map((d, i) => (
                <path key={i} d={d} fill="none" stroke="currentColor" strokeWidth="0.7" />
            ))}
        </svg>
    )
}