"use client"

import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card"
import { useReducedMotion } from "framer-motion"
import {
  CodeXml,
  GitBranch,
  GitPullRequest,
  ListChecks,
  ScanSearch,
  SearchCheck,
  Webhook,
  type LucideIcon,
} from "lucide-react"
import { useEffect, useState } from "react"
import { Reveal, SectionHeader, IconTile } from "@/components/marketing/sections/primitives"

const agents: { name: string; copy: string; icon: LucideIcon }[] = [
  { name: "Feedback Triage", copy: "Classifies requests, suggests duplicates, and asks for missing detail. Suggestions stay suggestions.", icon: ScanSearch },
  { name: "Implementation Planning", copy: "Writes the files, API impact, database impact, risks, and tests before anyone writes code.", icon: ListChecks },
  { name: "Code Implementation", copy: "Works in an isolated workspace on a branch. It cannot touch production or merge.", icon: CodeXml },
  { name: "Code Review", copy: "Checks the diff against the approved plan. A developer still decides what lands.", icon: SearchCheck },
]

export function ProductIntro() {
  return (
    <section className="baseboard bg-card/30">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 py-20 sm:px-6 lg:grid-cols-3">
        <Reveal>
          <h2 className="text-2xl font-semibold tracking-tight sm:text-3xl">One place for the path from request to release.</h2>
        </Reveal>
        <Reveal className="lg:col-span-2" delay={0.08}>
          <p className="text-base leading-7 text-muted-foreground">
            Customers follow a clear status. Developers see the inbox, the plan, the isolated execution, the pull request, and the deployment event. The same project can connect more than one GitHub repository. Permissions stay on the server.
          </p>
        </Reveal>
      </div>
    </section>
  )
}

export function Agents() {
  return (
    <section className="baseboard">
      <div className="mx-auto max-w-6xl px-4 py-20 sm:px-6">
        <SectionHeader eyebrow="Agents" title="Four agents. Narrow tools." copy="Each agent gets only the tools its job needs, nothing more." />
        <div className="mt-10 grid gap-4 md:grid-cols-2">
          {agents.map((agent, index) => (
            <Reveal key={agent.name} delay={index * 0.08}>
              <Card className="lift h-full">
                <CardHeader className="gap-4">
                  <IconTile icon={agent.icon} />
                  <CardTitle>{agent.name}</CardTitle>
                </CardHeader>
                <CardContent className="pt-1">
                  <p className="text-sm leading-6 text-muted-foreground">{agent.copy}</p>
                </CardContent>
              </Card>
              <div className="shelf-board -mt-1" aria-hidden />
            </Reveal>
          ))}
        </div>
      </div>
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
    <section className="baseboard bg-muted/30">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 py-20 sm:px-6 lg:grid-cols-[0.8fr_1.2fr] lg:items-center">
        <Reveal>
          <p className="font-mono text-xs text-primary">{"// dashboard"}</p>
          <h2 className="mt-2 text-2xl font-semibold tracking-tight sm:text-3xl">A quiet command center.</h2>
          <p className="mt-3 text-base leading-7 text-muted-foreground">
            Projects, open feedback, plans waiting for approval, and deployments that actually happened. Role-appropriate, and short on charts.
          </p>
        </Reveal>
        <div className="grid gap-3 rounded-xl border-[10px] border-slate-700 bg-background p-4 shadow-xl sm:grid-cols-2">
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
  const items: { title: string; copy: string; icon: LucideIcon }[] = [
    { title: "GitHub repositories", copy: "Connect more than one repository to a project.", icon: GitBranch },
    { title: "Pull requests", copy: "Changes arrive as a reviewed pull request, never a direct push.", icon: GitPullRequest },
    { title: "CI/CD webhooks", copy: "Duplicate delivery events do not create a second deployment.", icon: Webhook },
  ]
  return (
    <section className="mx-auto max-w-6xl px-4 py-20 sm:px-6">
      <SectionHeader eyebrow="Integrations" title="Fits the tools you already use" copy="Installation permissions stay least-privilege." />
      <div className="mt-10 grid gap-4 md:grid-cols-3">
        {items.map((item, index) => (
          <Reveal key={item.title} delay={index * 0.08}>
            <div className="lift flex h-full items-start gap-4 rounded-xl border border-border bg-card p-5">
              <IconTile icon={item.icon} />
              <div>
                <h3 className="text-base font-medium">{item.title}</h3>
                <p className="mt-1 text-sm leading-6 text-muted-foreground">{item.copy}</p>
              </div>
            </div>
          </Reveal>
        ))}
      </div>
    </section>
  )
}
