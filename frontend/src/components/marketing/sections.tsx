"use client"

import { RoboCharacter, type RoboState } from "@/components/mascot/robo"
import { LinkButton } from "@/components/ui/button"
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { AnimatePresence, motion, useReducedMotion } from "framer-motion"
import { useEffect, useState, type ReactNode } from "react"

const agents = [
  { name: "Feedback Triage", copy: "Classifies requests, suggests duplicates, and asks for missing detail. Suggestions stay suggestions." },
  { name: "Implementation Planning", copy: "Writes the files, API impact, database impact, risks, and tests before anyone writes code." },
  { name: "Code Implementation", copy: "Works in an isolated workspace on a branch. It cannot touch production or merge." },
  { name: "Code Review", copy: "Checks the diff against the approved plan. A developer still decides what lands." },
]

const steps = [
  { title: "Customers describe the work", copy: "Feature requests and bug reports land in the project with a business-friendly status." },
  { title: "Developers approve the plan", copy: "Nothing is implemented until a person reviews the plan and approves it." },
  { title: "The agent codes in isolation", copy: "Edits, tests, and logs stay in a restricted workspace. Developer edits are kept." },
  { title: "A human merges", copy: "The pull request opens on GitHub. CodeRobo never merges it. Deployment status comes from CI/CD." },
]

const beats: { label: string; state: RoboState }[] = [
  { label: "Feedback just arrived", state: "scanning" },
  { label: "Plan is ready for review", state: "thinking" },
  { label: "Coding in isolation", state: "working" },
  { label: "Waiting on a human merge", state: "waiting" },
]

const ease = [0.22, 1, 0.36, 1] as const

function Reveal({ children, className, delay = 0 }: { children: ReactNode; className?: string; delay?: number }) {
  const reduce = useReducedMotion()
  return (
    <motion.div
      className={className}
      initial={reduce ? false : { opacity: 0, y: 18 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, margin: "-60px" }}
      transition={{ duration: 0.55, delay, ease }}
    >
      {children}
    </motion.div>
  )
}

function HeroStage() {
  const reduce = useReducedMotion()
  const [index, setIndex] = useState(0)
  const beat = beats[index] ?? beats[0]

  useEffect(() => {
    if (reduce) return
    const timer = window.setInterval(() => setIndex((value) => (value + 1) % beats.length), 2800)
    return () => window.clearInterval(timer)
  }, [reduce])

  return (
    <div className="hero-float relative mx-auto w-full max-w-sm">
      <div className="hero-orb pointer-events-none absolute -inset-8 -z-10 rounded-full bg-primary/25 blur-3xl" aria-hidden />
      <div className="rounded-2xl border border-border bg-card p-6 shadow-[0_20px_60px_-36px] shadow-primary/70">
        <RoboCharacter state={reduce ? "welcome" : beat.state} className="mx-auto w-40" />
        <p className="mt-4 text-center text-sm text-muted-foreground">
          Robo stays with the work, from the first request to a reviewed pull request.
        </p>
        {reduce ? null : (
          <div className="mt-2 flex h-5 items-center justify-center">
            <AnimatePresence mode="wait">
              <motion.p
                key={beat.label}
                className="text-center text-xs font-medium text-primary"
                initial={{ opacity: 0, y: 8 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -8 }}
                transition={{ duration: 0.35, ease }}
              >
                {beat.label}
              </motion.p>
            </AnimatePresence>
          </div>
        )}
      </div>
    </div>
  )
}

export function Hero() {
  const reduce = useReducedMotion()
  return (
    <section className="relative mx-auto grid max-w-6xl items-center gap-10 overflow-hidden px-4 py-16 sm:px-6 lg:grid-cols-[1.2fr_0.8fr] lg:py-24">
      <motion.div
        initial={reduce ? false : { opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.6, ease }}
      >
        <p className="text-xs font-medium tracking-[0.16em] text-primary uppercase">Bridge the Gap</p>
        <h1 className="mt-3 max-w-xl text-4xl leading-tight font-semibold tracking-tight sm:text-5xl">
          From customer feedback to production-ready code.
        </h1>
        <p className="mt-4 max-w-xl text-base leading-7 text-muted-foreground">
          Your AI engineering team handles the repetitive work. Your developers stay in control.
        </p>
        <div className="mt-8 flex flex-wrap gap-3">
          <LinkButton href="/signup" size="lg">
            Get Started
          </LinkButton>
          <LinkButton href="/product" size="lg" variant="outline">
            Explore Platform
          </LinkButton>
        </div>
      </motion.div>
      <motion.div
        initial={reduce ? false : { opacity: 0, scale: 0.96 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 0.7, delay: 0.12, ease }}
      >
        <HeroStage />
      </motion.div>
    </section>
  )
}

export function ProductIntro() {
  return (
    <section className="border-t border-border bg-card/40">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 py-16 sm:px-6 lg:grid-cols-3">
        <Reveal>
          <h2 className="text-2xl font-semibold tracking-tight">One place for the path from request to release.</h2>
        </Reveal>
        <Reveal className="lg:col-span-2" delay={0.08}>
          <p className="text-sm leading-6 text-muted-foreground">
            Customers follow a clear status. Developers see the inbox, the plan, the isolated execution, the pull request, and the deployment event. The same project can connect more than one GitHub repository. Permissions stay on the server.
          </p>
        </Reveal>
      </div>
    </section>
  )
}

export function HowItWorks() {
  return (
    <section className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
      <Reveal>
        <h2 className="text-2xl font-semibold tracking-tight">How CodeRobo works</h2>
      </Reveal>
      <div className="mt-8 grid gap-4 md:grid-cols-2">
        {steps.map((step, index) => (
          <Reveal key={step.title} delay={index * 0.08}>
            <div className="lift rounded-xl border border-border bg-card p-5">
              <p className="text-xs font-medium text-primary">0{index + 1}</p>
              <h3 className="mt-2 text-base font-medium">{step.title}</h3>
              <p className="mt-2 text-sm leading-6 text-muted-foreground">{step.copy}</p>
            </div>
          </Reveal>
        ))}
      </div>
    </section>
  )
}

export function Agents() {
  return (
    <section className="border-t border-border">
      <div className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
        <Reveal>
          <h2 className="text-2xl font-semibold tracking-tight">Four agents. Narrow tools.</h2>
        </Reveal>
        <div className="mt-8 grid gap-4 md:grid-cols-2">
          {agents.map((agent, index) => (
            <Reveal key={agent.name} delay={index * 0.08}>
              <Card className="lift">
                <CardHeader>
                  <CardTitle>{agent.name}</CardTitle>
                </CardHeader>
                <CardContent className="pt-3">
                  <p className="text-sm leading-6 text-muted-foreground">{agent.copy}</p>
                </CardContent>
              </Card>
            </Reveal>
          ))}
        </div>
      </div>
    </section>
  )
}

export function DeveloperControl() {
  const points = [
    "The implementation plan is visible before approval. A later change needs approval again.",
    "AI cannot merge a pull request. Merge happens in GitHub, by a person.",
    "A feature is marked deployed only after a verified CI/CD event.",
  ]
  return (
    <section className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
      <Reveal>
        <div className="rounded-2xl border border-border bg-card px-6 py-8 sm:px-8">
          <h2 className="text-2xl font-semibold tracking-tight">Developers approve the work.</h2>
          <div className="mt-4 grid gap-3 text-sm leading-6 text-muted-foreground">
            {points.map((point, index) => (
              <Reveal key={point} delay={0.08 + index * 0.08}>
                <p>{point}</p>
              </Reveal>
            ))}
          </div>
        </div>
      </Reveal>
    </section>
  )
}

export function DashboardPreview() {
  const reduce = useReducedMotion()
  const tiles = ["Feedback inbox", "Plans awaiting approval", "Isolated executions", "Verified deployments"]
  const [active, setActive] = useState(0)

  useEffect(() => {
    if (reduce) return
    const timer = window.setInterval(() => setActive((value) => (value + 1) % tiles.length), 1600)
    return () => window.clearInterval(timer)
  }, [reduce, tiles.length])

  return (
    <section className="border-t border-border bg-muted/40">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 py-16 sm:px-6 lg:grid-cols-[0.8fr_1.2fr] lg:items-center">
        <Reveal>
          <h2 className="text-2xl font-semibold tracking-tight">A quiet command center.</h2>
          <p className="mt-3 text-sm leading-6 text-muted-foreground">
            Projects, open feedback, plans waiting for approval, and deployments that actually happened. Role-appropriate, and short on charts.
          </p>
        </Reveal>
        <div className="grid gap-3 rounded-2xl border border-border bg-background p-4 sm:grid-cols-2">
          {tiles.map((item, index) => (
            <Reveal key={item} delay={index * 0.07}>
              <div className="lift flex items-center gap-2 rounded-lg border border-border bg-card px-4 py-5 text-sm font-medium">
                <span
                  className={`size-2 rounded-full bg-primary ${!reduce && active === index ? "live-dot" : "opacity-30"}`}
                  aria-hidden
                />
                {item}
              </div>
            </Reveal>
          ))}
        </div>
      </div>
    </section>
  )
}

export function Integrations() {
  return (
    <section className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
      <Reveal>
        <h2 className="text-2xl font-semibold tracking-tight">Integrations</h2>
        <p className="mt-3 max-w-2xl text-sm leading-6 text-muted-foreground">
          GitHub repositories, pull requests, and CI/CD webhooks. Installation permissions stay least-privilege. Duplicate delivery events do not create a second deployment.
        </p>
      </Reveal>
    </section>
  )
}

export function SecuritySection() {
  const items = [
    ["Sessions stay on the server", "The browser talks to the Next.js app. Spring Security checks a short-lived internal token. The signing key never reaches the browser."],
    ["Project membership is explicit", "A workspace role does not open a project. Customers request access. Invitations are one-time and bound to an email and role."],
    ["Execution is isolated", "Each run has a restricted workspace. Agents receive only their tool group. Secrets are not written into prompts or logs."],
  ] as const
  return (
    <section className="border-t border-border">
      <div className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
        <Reveal>
          <h2 className="text-2xl font-semibold tracking-tight">Security</h2>
        </Reveal>
        <div className="mt-8 grid gap-4 md:grid-cols-3">
          {items.map(([title, copy], index) => (
            <Reveal key={title} delay={index * 0.08}>
              <div className="lift h-full rounded-xl border border-border bg-card p-5">
                <h3 className="text-base font-medium">{title}</h3>
                <p className="mt-2 text-sm leading-6 text-muted-foreground">{copy}</p>
              </div>
            </Reveal>
          ))}
        </div>
      </div>
    </section>
  )
}

export function FinalCta() {
  return (
    <section className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
      <Reveal>
        <div className="flex flex-col items-start justify-between gap-6 rounded-2xl border border-border bg-card px-6 py-8 sm:flex-row sm:items-center sm:px-8">
          <div>
            <h2 className="text-2xl font-semibold tracking-tight">Start with a workspace.</h2>
            <p className="mt-2 text-sm text-muted-foreground">Create the workspace, connect a project, and keep the approval gate in front of the code.</p>
          </div>
          <LinkButton href="/signup" size="lg">
            Get Started
          </LinkButton>
        </div>
      </Reveal>
    </section>
  )
}
