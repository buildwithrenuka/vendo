"use client"

import { LinkButton } from "@/components/ui/button"
import {
  ArrowRight,
  KeyRound,
  ShieldCheck,
  UsersRound,
  type LucideIcon,
} from "lucide-react"
import { Reveal, SectionHeader, IconTile } from "@/components/marketing/sections/primitives"

export function SecuritySection() {
  const items: { title: string; copy: string; icon: LucideIcon }[] = [
    { title: "Sessions stay on the server", copy: "The browser talks to the Next.js app. Spring Security checks a short-lived internal token. The signing key never reaches the browser.", icon: KeyRound },
    { title: "Project membership is explicit", copy: "A workspace role does not open a project. Customers request access. Invitations are one-time and bound to an email and role.", icon: UsersRound },
    { title: "Execution is isolated", copy: "Each run has a restricted workspace. Agents receive only their tool group. Secrets are not written into prompts or logs.", icon: ShieldCheck },
  ]
  return (
    <section className="baseboard">
      <div className="mx-auto max-w-6xl px-4 py-20 sm:px-6">
        <SectionHeader eyebrow="Security" title="Built so nothing ships unreviewed" />
        <div className="mt-10 grid gap-4 md:grid-cols-3">
          {items.map((item, index) => (
            <Reveal key={item.title} delay={index * 0.08}>
              <div className="lift h-full rounded-xl border border-border bg-card p-6">
                <IconTile icon={item.icon} />
                <h3 className="mt-4 text-base font-medium">{item.title}</h3>
                <p className="mt-2 text-sm leading-6 text-muted-foreground">{item.copy}</p>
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
    <section className="mx-auto max-w-6xl px-4 py-20 sm:px-6">
      <Reveal>
        <div className="cta-glow flex flex-col items-start justify-between gap-6 rounded-2xl border border-border bg-card px-6 py-10 sm:flex-row sm:items-center sm:px-10">
          <div>
            <h2 className="text-2xl font-semibold tracking-tight sm:text-3xl">Start with a workspace.</h2>
            <p className="mt-2 max-w-lg text-base leading-7 text-muted-foreground">
              Create the workspace, connect a project, and keep the approval gate in front of the code.
            </p>
          </div>
          <LinkButton href="/signup" size="lg" className="h-11 px-5 text-base">
            Get Started
            <ArrowRight data-icon="inline-end" />
          </LinkButton>
        </div>
        <div className="doormat mx-auto mt-6 w-56 rounded-sm py-1.5 text-center font-mono text-xs text-foreground/80">
          Welcome home
        </div>
      </Reveal>
    </section>
  )
}
