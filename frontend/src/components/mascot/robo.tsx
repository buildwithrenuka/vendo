import { cn } from "@/lib/utils"
import type { ReactNode } from "react"

export type RoboState =
  | "idle"
  | "welcome"
  | "thinking"
  | "scanning"
  | "working"
  | "waiting"
  | "success"
  | "error"
  | "help"
  | "walking"
  | "dancing"

export function RoboCharacter({ state = "idle", className }: { state?: RoboState; className?: string }) {
  return (
    <svg viewBox="0 0 160 188" className={cn("robo h-auto w-full", className)} data-state={state} aria-hidden>
      <g className="robo-body">
        <g className="robo-leg-l">
          <rect x="58" y="156" width="14" height="18" rx="5" fill="#26407a" />
          <rect x="54" y="170" width="22" height="10" rx="5" fill="#f6fbee" stroke="#9fc3e6" />
          <path d="M57 179 H73" stroke="#a6e06a" strokeWidth="2" strokeLinecap="round" />
        </g>
        <g className="robo-leg-r">
          <rect x="88" y="156" width="14" height="18" rx="5" fill="#26407a" />
          <rect x="84" y="170" width="22" height="10" rx="5" fill="#f6fbee" stroke="#9fc3e6" />
          <path d="M87 179 H103" stroke="#a6e06a" strokeWidth="2" strokeLinecap="round" />
        </g>
        <rect x="28" y="28" width="104" height="78" rx="22" fill="#f6fbee" stroke="#3f8a1e" strokeWidth="3" />
        <rect className="robo-face" x="42" y="42" width="76" height="46" rx="12" fill="#071422" />
        <circle cx="66" cy="65" r="6" fill="#a6e06a" />
        <circle cx="94" cy="65" r="6" fill="#a6e06a" />
        <rect className="robo-lid" x="58" y="56" width="16" height="16" rx="4" fill="#071422" />
        <rect className="robo-lid" x="86" y="56" width="16" height="16" rx="4" fill="#071422" />
        <path d="M71 79 Q80 86 89 78" fill="none" stroke="#a6e06a" strokeWidth="3" strokeLinecap="round" />
        <rect x="53" y="52" width="28" height="26" rx="7" fill="none" stroke="#d4f59a" strokeWidth="3" />
        <rect x="79" y="52" width="28" height="26" rx="7" fill="none" stroke="#d4f59a" strokeWidth="3" />
        <rect x="79" y="62" width="2" height="4" fill="#d4f59a" />
        <path d="M32 38 Q32 8 80 8 Q128 8 128 38 Z" fill="#1c1c24" />
        <path d="M80 8 V38" stroke="#2c2c38" strokeWidth="2" />
        <rect x="28" y="33" width="104" height="9" rx="4.5" fill="#101016" />
        <path d="M122 33 L154 36 Q158 42 150 42 L120 42 Z" fill="#e8743b" stroke="#8f3f15" strokeWidth="1.5" />
        <text x="64" y="28" textAnchor="middle" fontSize="11" fontWeight="800" fontFamily="ui-monospace, monospace" fill="#a6e06a">
          {"</>"}
        </text>
        <path d="M26 44 C26 -4 134 -4 134 44" fill="none" stroke="#172714" strokeWidth="5" strokeLinecap="round" />
        <rect x="19" y="44" width="14" height="30" rx="7" fill="#172714" stroke="#a6e06a" strokeWidth="1.5" />
        <rect x="127" y="44" width="14" height="30" rx="7" fill="#172714" stroke="#a6e06a" strokeWidth="1.5" />
        <circle cx="80" cy="8" r="4" fill="#a6e06a" />
        <g className="robo-shades">
          <rect x="48" y="53" width="64" height="20" rx="7" fill="#05080f" stroke="#d4f59a" strokeWidth="1.5" />
          <path d="M56 58 L66 58 M60 63 L64 63" stroke="#d4f59a" strokeWidth="2" strokeLinecap="round" opacity="0.8" />
        </g>
        <rect x="48" y="112" width="64" height="46" rx="16" fill="#e8743b" stroke="#8f3f15" strokeWidth="2" />
        <path d="M62 112 Q80 130 98 112" fill="#b85320" stroke="#8f3f15" strokeWidth="2" />
        <path d="M74 120 V134 M86 120 V134" stroke="#fff3e6" strokeWidth="2" strokeLinecap="round" />
        <text x="80" y="150" textAnchor="middle" fontSize="12" fontWeight="700" fontFamily="ui-monospace, monospace" fill="#fff3e6">
          {"</>"}
        </text>
        <path d="M58 113 Q80 146 102 113" fill="none" stroke="#ffcf33" strokeWidth="3" strokeLinecap="round" strokeDasharray="5 2" />
        <circle cx="80" cy="136" r="6" fill="#ffcf33" stroke="#b8860b" strokeWidth="1.5" />
        <text x="80" y="140" textAnchor="middle" fontSize="9" fontWeight="800" fontFamily="ui-monospace, monospace" fill="#7a5600">
          $
        </text>
        <g className="robo-laptop">
          <rect x="50" y="116" width="60" height="36" rx="5" fill="#d7e2ee" stroke="#8aa7c4" strokeWidth="2" />
          <circle cx="80" cy="134" r="4" fill="#3f8a1e" />
          <rect x="56" y="121" width="9" height="7" rx="2" fill="#e8743b" />
          <rect x="97" y="140" width="8" height="8" rx="2" fill="#a6e06a" />
        </g>
        <rect className="robo-arm" x="16" y="116" width="30" height="12" rx="6" fill="#e8743b" stroke="#8f3f15" />
        <rect className="robo-arm-r" x="114" y="116" width="30" height="12" rx="6" fill="#e8743b" stroke="#8f3f15" />
        <g className="robo-mug">
          <rect x="131" y="104" width="16" height="18" rx="3" fill="#f6fbee" stroke="#9fc3e6" />
          <path d="M147 108 Q154 110 147 117" fill="none" stroke="#9fc3e6" strokeWidth="2.5" />
          <rect x="134" y="107" width="10" height="3" rx="1.5" fill="#6b3b1e" />
          <path className="robo-steam" d="M136 100 Q133 95 137 91" fill="none" stroke="#9fc3e6" strokeWidth="1.5" strokeLinecap="round" />
          <path className="robo-steam robo-steam-b" d="M142 100 Q139 95 143 91" fill="none" stroke="#9fc3e6" strokeWidth="1.5" strokeLinecap="round" />
        </g>
        <circle cx="19" cy="122" r="5" fill="#f6fbee" stroke="#9fc3e6" />
        <circle cx="141" cy="122" r="5" fill="#f6fbee" stroke="#9fc3e6" />
      </g>
    </svg>
  )
}

export function RoboAssistant({
  state = "idle",
  message,
  action,
  dismissible = false,
  onDismiss,
}: {
  state?: RoboState
  message: string
  action?: ReactNode
  dismissible?: boolean
  onDismiss?: () => void
}) {
  return (
    <aside className="flex items-end gap-3 rounded-xl border border-border bg-card p-4">
      <RoboCharacter state={state} className="w-16 shrink-0" />
      <div className="min-w-0 flex-1">
        <p className="text-sm leading-6 text-foreground">{message}</p>
        {action ? <div className="mt-3">{action}</div> : null}
      </div>
      {dismissible ? (
        <button type="button" onClick={onDismiss} className="text-xs text-muted-foreground hover:text-foreground">
          Dismiss
        </button>
      ) : null}
    </aside>
  )
}
