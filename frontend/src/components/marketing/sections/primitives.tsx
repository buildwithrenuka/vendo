"use client"

import { motion, useReducedMotion } from "framer-motion"
import {
  type LucideIcon,
} from "lucide-react"
import { type ReactNode } from "react"

export const ease = [0.22, 1, 0.36, 1] as const


export function Reveal({ children, className, delay = 0 }: { children: ReactNode; className?: string; delay?: number }) {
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


export function SectionHeader({ eyebrow, title, copy }: { eyebrow: string; title: string; copy?: string }) {
  return (
    <Reveal className="max-w-2xl">
      <p className="font-mono text-xs text-primary">{"// "}{eyebrow.toLowerCase()}</p>
      <h2 className="mt-2 text-2xl font-semibold tracking-tight sm:text-3xl">{title}</h2>
      {copy ? <p className="mt-3 text-base leading-7 text-muted-foreground">{copy}</p> : null}
    </Reveal>
  )
}


export function IconTile({ icon: Icon }: { icon: LucideIcon }) {
  return (
    <span className="inline-flex size-10 items-center justify-center rounded-lg border border-border bg-primary/10 text-primary">
      <Icon className="size-5" aria-hidden />
    </span>
  )
}
