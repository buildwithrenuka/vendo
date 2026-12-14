"use client"

import { RoboCharacter, type RoboState } from "@/components/mascot/robo"
import { useLightSwitch } from "@/components/mascot/use-light-switch"
import { AnimatePresence, motion, useReducedMotion } from "framer-motion"
import { Bug, Check, GitPullRequest, Lightbulb, LightbulbOff, Loader2, Sparkles } from "lucide-react"
import { useEffect, useState, type ReactNode } from "react"

type Phase = { label: string; state: RoboState; x: number }

const phases: Phase[] = [
  { label: "Triaging new feedback", state: "scanning", x: 0 },
  { label: "Drafting the plan", state: "thinking", x: 0 },
  { label: "Coding in isolation, vibing to lo-fi", state: "working", x: 0 },
  { label: "Waiting on a human merge", state: "waiting", x: 1 },
]

const ease = [0.22, 1, 0.36, 1] as const
const WALK_MS = 1100
const PHASE_MS = 4200

const feedback = [
  { text: "Export invoices as CSV", tag: "Feature", icon: Lightbulb },
  { text: "Login button does nothing", tag: "Bug", icon: Bug },
  { text: "Export to CSV, please", tag: "Duplicate", icon: Sparkles },
]

const plan = ["Add /invoices/export endpoint", "Stream rows as CSV", "Cover with API tests"]
const code = [
  { indent: 0, parts: [["async function ", "text-primary"], ["exportCsv", "text-chart-2"], ["() {", "text-foreground/70"]] },
  { indent: 1, parts: [["const ", "text-primary"], ["rows = await db.all()", "text-foreground/80"]] },
  { indent: 1, parts: [["return ", "text-primary"], ["toCsv(rows)", "text-foreground/80"]] },
  { indent: 0, parts: [["}", "text-foreground/70"]] },
] as const

function Panel({ title, children }: { title: string; children: ReactNode }) {
  return (
    <div className="w-full rounded-lg border border-border bg-background/80 p-3 shadow-sm backdrop-blur">
      <p className="mb-2 font-mono text-[10px] text-muted-foreground">
        <span className="text-primary">$</span> {title}
      </p>
      {children}
    </div>
  )
}

function TriagePanel() {
  return (
    <Panel title="triage --inbox">
      <ul className="grid grid-cols-[minmax(0,1fr)] gap-1.5">
        {feedback.map((item, index) => (
          <motion.li
            key={item.text}
            className="flex items-center justify-between gap-2 rounded-md border border-border bg-card px-2 py-1.5 text-[11px]"
            initial={{ opacity: 0, x: 24 }}
            animate={{ opacity: 1, x: 0 }}
            transition={{ duration: 0.4, delay: 0.15 + index * 0.35, ease }}
          >
            <span className="min-w-0 truncate">{item.text}</span>
            <motion.span
              className="inline-flex shrink-0 items-center gap-1 rounded-full bg-primary/15 px-1.5 py-0.5 text-[10px] font-medium text-primary"
              initial={{ opacity: 0, scale: 0.6 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ duration: 0.3, delay: 0.55 + index * 0.35, ease }}
            >
              <item.icon className="size-3" aria-hidden />
              {item.tag}
            </motion.span>
          </motion.li>
        ))}
      </ul>
    </Panel>
  )
}

function PlanPanel() {
  return (
    <Panel title="plan --approve">
      <ul className="grid gap-2">
        {plan.map((item, index) => (
          <motion.li
            key={item}
            className="flex items-center gap-2 text-[11px]"
            initial={{ opacity: 0, y: 6 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.35, delay: 0.2 + index * 0.45, ease }}
          >
            <motion.span
              className="inline-flex size-4 shrink-0 items-center justify-center rounded-full bg-primary text-primary-foreground"
              initial={{ scale: 0 }}
              animate={{ scale: 1 }}
              transition={{ duration: 0.25, delay: 0.5 + index * 0.45, ease }}
            >
              <Check className="size-2.5" aria-hidden />
            </motion.span>
            {item}
          </motion.li>
        ))}
      </ul>
    </Panel>
  )
}

function CodePanel() {
  return (
    <Panel title="vim csv_export.ts">
      <div className="grid gap-1 font-mono text-[10px] leading-4 sm:text-[11px]">
        {code.map((line, index) => (
          <motion.div
            key={index}
            className="overflow-hidden whitespace-nowrap"
            style={{ paddingLeft: `${line.indent * 14}px` }}
            initial={{ clipPath: "inset(0 100% 0 0)" }}
            animate={{ clipPath: "inset(0 0% 0 0)" }}
            transition={{ duration: 0.6, delay: 0.2 + index * 0.6, ease: "linear" }}
          >
            {line.parts.map(([text, tone]) => (
              <span key={text} className={tone}>
                {text}
              </span>
            ))}
          </motion.div>
        ))}
        <span className="cursor-blink h-3 w-1.5 bg-primary" aria-hidden />
      </div>
    </Panel>
  )
}

function MergePanel() {
  return (
    <Panel title="gh pr status">
      <motion.div
        className="flex items-center gap-2 text-[11px]"
        initial={{ opacity: 0, y: 8 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.4, ease }}
      >
        <GitPullRequest className="size-4 text-primary" aria-hidden />
        <span className="font-medium">Add CSV export</span>
      </motion.div>
      <div className="mt-3 flex items-center justify-between gap-2">
        <span className="inline-flex items-center gap-1 text-[10px] text-muted-foreground">
          <Loader2 className="size-3 animate-spin" aria-hidden />
          Awaiting review
        </span>
        <span className="rounded-md bg-primary/15 px-2 py-1 text-[10px] font-medium text-primary">Merge</span>
      </div>
    </Panel>
  )
}

const panels = [TriagePanel, PlanPanel, CodePanel, MergePanel]

export function RoboScene() {
  const reduce = useReducedMotion()
  const [index, setIndex] = useState(0)
  const [walking, setWalking] = useState(false)
  const { dark, flip, flipLight } = useLightSwitch()
  const phase = phases[index] ?? phases[0]
  const Active = panels[index] ?? TriagePanel

  useEffect(() => {
    if (reduce) return
    let current = 0
    let stop: number | undefined
    const timer = window.setInterval(() => {
      current = (current + 1) % phases.length
      setIndex(current)
      // The robot walks whenever it changes position: towards the PR, and back to its desk
      setWalking(current === 3 || current === 0)
      window.clearTimeout(stop)
      stop = window.setTimeout(() => setWalking(false), WALK_MS)
    }, PHASE_MS)
    return () => {
      window.clearInterval(timer)
      window.clearTimeout(stop)
    }
  }, [reduce])

  const roboState: RoboState = reduce
    ? "welcome"
    : flip === "press"
      ? "welcome"
      : flip || walking
        ? "walking"
        : phase.state

  return (
    <div className="hero-float relative mx-auto w-full max-w-md">
      <div className="hero-orb pointer-events-none absolute -inset-8 -z-10 rounded-full bg-chart-4/15 blur-3xl" aria-hidden />
      <div className="overflow-hidden rounded-xl border border-border bg-card shadow-[0_20px_60px_-36px] shadow-primary/60">
        <div className="relative h-[22rem] overflow-hidden bg-[var(--wall)] sm:h-96">
          <div className="absolute top-4 left-4 h-20 w-24 rounded-md border-4 border-[var(--wood)] bg-gradient-to-b from-[#0c2010] to-[#1d4a1c]" aria-hidden>
            <span className="absolute top-2 right-3 size-4 rounded-full bg-yellow-100 shadow-[0_0_12px_2px] shadow-yellow-100/60" />
            <span className="absolute top-3 left-3 size-0.5 rounded-full bg-white/80" />
            <span className="absolute top-8 left-8 size-0.5 rounded-full bg-white/70" />
            <span className="absolute top-10 left-4 size-0.5 rounded-full bg-white/60" />
            <span className="absolute inset-y-0 left-1/2 w-0.5 bg-[var(--wood)]" />
          </div>
          <div className="absolute top-5 left-32 flex h-14 w-11 items-center justify-center rounded-sm border-2 border-[var(--wood)] bg-card font-mono text-[11px] font-bold text-primary" aria-hidden>
            {"</>"}
          </div>
          <div className="absolute top-12 right-4 flex w-28 items-end gap-1 border-b-4 border-[var(--wood)] pb-0" aria-hidden>
            <span className="h-7 w-2 rounded-t-sm bg-chart-4" />
            <span className="h-9 w-2 rounded-t-sm bg-primary" />
            <span className="h-6 w-2 rounded-t-sm bg-chart-2" />
            <span className="ml-auto mr-1 h-6 w-5 rounded-t-full bg-[#6fae3a]/90" />
            <span className="mb-0 h-3 w-5 rounded-sm bg-[var(--wood-dark)]" />
          </div>
          <button
            type="button"
            onClick={flipLight}
            aria-label={dark ? "Turn the room light on" : "Turn the room light off"}
            className="absolute bottom-[5.5rem] left-[8rem] z-20 flex h-11 w-7 cursor-pointer flex-col items-center justify-center gap-1 rounded-sm border-2 border-border bg-card shadow-md transition-colors hover:border-primary"
          >
            {dark ? <LightbulbOff className="size-3 text-muted-foreground" aria-hidden /> : <Lightbulb className="size-3 text-chart-4" aria-hidden />}
            <span className={`h-4 w-3 rounded-sm bg-muted-foreground/50 transition-transform ${dark ? "translate-y-1" : "-translate-y-0.5"}`} aria-hidden />
          </button>
          <div className="absolute inset-x-0 bottom-0 h-16 border-t-2 border-[var(--wood-dark)] bg-[var(--wood)]" aria-hidden />
          <div className="absolute right-3 bottom-16 left-[40%] h-3 rounded-sm bg-[var(--wood-dark)]" aria-hidden />
          <div className="absolute bottom-[4.75rem] left-[40%] h-16 w-1.5 bg-[var(--wood-dark)]" aria-hidden />
          <div className="absolute right-6 bottom-[4.75rem] h-16 w-1.5 bg-[var(--wood-dark)]" aria-hidden />
          <div className="absolute right-4 bottom-[4.75rem] size-16 rounded-full bg-chart-4/30 blur-2xl" aria-hidden />
          <div className="absolute right-5 bottom-[4.75rem] h-9 w-0.5 origin-bottom rotate-12 bg-muted-foreground" aria-hidden />
          <div className="absolute right-7 bottom-[7.4rem] h-3 w-6 -rotate-12 rounded-t-full bg-chart-4" aria-hidden />
          <div className="absolute right-8 bottom-[4.75rem] left-[41%]">
            <AnimatePresence mode="wait">
              <motion.div
                key={index}
                className="min-w-0 overflow-hidden rounded-lg border-[3px] border-muted-foreground/40 bg-background p-1 shadow-lg"
                initial={reduce ? false : { opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={reduce ? undefined : { opacity: 0, y: -8 }}
                transition={{ duration: 0.3, ease }}
              >
                <Active />
              </motion.div>
            </AnimatePresence>
            <div className="mx-auto h-3 w-3 bg-muted-foreground/40" aria-hidden />
            <div className="mx-auto h-1.5 w-12 rounded-sm bg-muted-foreground/40" aria-hidden />
          </div>
          <motion.div
            className="absolute bottom-3 left-3 z-10 w-24 sm:w-28"
            animate={{ x: reduce ? 0 : flip === "walk" || flip === "press" ? 34 : phase.x * 10 }}
            transition={{ duration: flip ? 0.8 : WALK_MS / 1000, ease: "easeInOut" }}
          >
            {!reduce && roboState === "working" ? (
              <div className="pointer-events-none absolute -top-2 right-2 font-mono text-primary" aria-hidden>
                {["♪", "♫", "♪"].map((note, i) => (
                  <span
                    key={i}
                    className="absolute text-sm opacity-0"
                    style={{ left: i * 12, animation: `note-float 2s ease-out ${i * 0.6}s infinite` }}
                  >
                    {note}
                  </span>
                ))}
              </div>
            ) : null}
            <RoboCharacter state={roboState} className="w-full" />
            <div className="mx-auto -mt-1 h-1.5 w-3/4 rounded-full bg-black/25 blur-sm" aria-hidden />
          </motion.div>
        </div>
        <div className="flex items-center justify-between gap-3 border-t border-border bg-background/40 px-4 py-3">
          <p className="flex items-center gap-2 font-mono text-xs text-foreground">
            <span className="live-dot size-1.5 rounded-full bg-primary" aria-hidden />
            {reduce ? "Robo stays with the work" : phase.label}
          </p>
          <div className="flex gap-1.5" aria-hidden>
            {phases.map((item, i) => (
              <span
                key={item.label}
                className={`h-1 rounded-full transition-all duration-300 ${i === index ? "w-5 bg-primary" : "w-1.5 bg-border"}`}
              />
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
