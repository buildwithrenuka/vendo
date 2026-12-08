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

export function RoboCharacter({ state = "idle", className }: { state?: RoboState; className?: string }) {
  return (
    <svg viewBox="0 0 160 188" className={cn("robo h-auto w-full", className)} data-state={state} aria-hidden>
      <g className="robo-body">
        <rect x="58" y="18" width="44" height="10" rx="4" fill="#d7eaf8" />
        <rect x="74" y="6" width="12" height="16" rx="4" fill="#00b4e6" />
        <rect x="28" y="28" width="104" height="78" rx="22" fill="#f4fbff" stroke="#0077ff" strokeWidth="3" />
        <rect className="robo-face" x="42" y="42" width="76" height="46" rx="12" fill="#071422" />
        <circle cx="66" cy="65" r="6" fill="#2ee0ff" />
        <circle cx="94" cy="65" r="6" fill="#2ee0ff" />
        <rect className="robo-lid" x="58" y="56" width="16" height="16" rx="4" fill="#071422" />
        <rect className="robo-lid" x="86" y="56" width="16" height="16" rx="4" fill="#071422" />
        <rect x="70" y="78" width="20" height="4" rx="2" fill="#00c2e8" />
        <rect x="48" y="112" width="64" height="46" rx="16" fill="#f4fbff" stroke="#1e4d80" strokeWidth="2" />
        <rect x="72" y="124" width="16" height="16" rx="4" fill="#0077ff" />
        <rect className="robo-arm" x="16" y="116" width="28" height="12" rx="6" fill="#f4fbff" stroke="#0077ff" />
        <rect x="116" y="116" width="28" height="12" rx="6" fill="#f4fbff" stroke="#0077ff" />
        <rect x="58" y="158" width="14" height="22" rx="6" fill="#d7eaf8" />
        <rect x="88" y="158" width="14" height="22" rx="6" fill="#d7eaf8" />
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
