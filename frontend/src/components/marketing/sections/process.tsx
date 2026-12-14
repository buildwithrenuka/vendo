"use client"

import {
  Check,
  ClipboardCheck,
  GitMerge,
  MessageSquareText,
  Box,
  type LucideIcon,
} from "lucide-react"
import { Reveal, SectionHeader } from "@/components/marketing/sections/primitives"

const steps: { title: string; copy: string; icon: LucideIcon }[] = [
  { title: "Customers describe the work", copy: "Feature requests and bug reports land in the project with a business-friendly status.", icon: MessageSquareText },
  { title: "Developers approve the plan", copy: "Nothing is implemented until a person reviews the plan and approves it.", icon: ClipboardCheck },
  { title: "The agent codes in isolation", copy: "Edits, tests, and logs stay in a restricted workspace. Developer edits are kept.", icon: Box },
  { title: "A human merges", copy: "The pull request opens on GitHub. CodeRobo never merges it. Deployment status comes from CI/CD.", icon: GitMerge },
]

export function HowItWorks() {
  return (
    <section className="mx-auto max-w-6xl px-4 py-20 sm:px-6">
      <SectionHeader eyebrow="Workflow" title="How CodeRobo works" copy="Four steps from a customer request to a merged pull request, with a person at every gate." />
      <div className="cork mt-10 grid gap-8 rounded-xl p-6 pt-9 sm:p-10 sm:pt-12 md:grid-cols-2">
        {steps.map((step, index) => (
          <Reveal key={step.title} delay={index * 0.08}>
            <div
              className="sticky-note lift h-full rounded-sm p-6"
              style={{ transform: `rotate(${[-1.6, 1.2, 0.8, -1][index % 4]}deg)` }}
            >
              <div className="flex items-center justify-between">
                <step.icon className="size-6 text-[#7a4b00]" aria-hidden />
                <span className="font-mono text-sm font-bold text-[#7a4b00] tabular-nums">#0{index + 1}</span>
              </div>
              <h3 className="mt-4 text-base font-semibold">{step.title}</h3>
              <p className="mt-2 text-sm leading-6 text-[#5c4a1a]">{step.copy}</p>
            </div>
          </Reveal>
        ))}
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
    <section className="mx-auto max-w-6xl px-4 py-20 sm:px-6">
      <Reveal>
        <div className="wood-frame rounded-md bg-card px-6 py-10 sm:px-10">
          <h2 className="text-2xl font-semibold tracking-tight sm:text-3xl">Developers approve the work.</h2>
          <div className="mt-6 grid gap-4 text-base leading-7 text-muted-foreground">
            {points.map((point, index) => (
              <Reveal key={point} delay={0.08 + index * 0.08}>
                <p className="flex items-start gap-3">
                  <Check className="mt-1 size-4 shrink-0 text-primary" aria-hidden />
                  {point}
                </p>
              </Reveal>
            ))}
          </div>
        </div>
      </Reveal>
    </section>
  )
}
