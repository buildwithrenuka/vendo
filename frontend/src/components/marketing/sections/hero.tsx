"use client"

import { RoboScene } from "@/components/mascot/robo-scene"
import { LinkButton } from "@/components/ui/button"
import { motion, useReducedMotion } from "framer-motion"
import {
  ArrowRight,
  ShieldCheck,
} from "lucide-react"
import { ease } from "@/components/marketing/sections/primitives"

const trust = ["Human-approved plans", "Isolated execution", "You press merge"]

export function Hero() {
  const reduce = useReducedMotion()
  return (
    <section className="relative overflow-hidden">
      <div className="hero-grid pointer-events-none absolute inset-0 -z-10" aria-hidden />
      <div className="string-lights pointer-events-none absolute inset-x-0 top-0" aria-hidden />
      <div className="mx-auto grid max-w-6xl items-center gap-12 px-4 py-16 sm:px-6 lg:grid-cols-[1.2fr_0.8fr] lg:py-28">
        <motion.div
          initial={reduce ? false : { opacity: 0, y: 20 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, ease }}
        >
          <p className="inline-flex items-center gap-2 rounded-full border border-border bg-card/70 px-3 py-1 text-xs font-medium text-muted-foreground">
            <span className="live-dot size-1.5 rounded-full bg-primary" aria-hidden />
            Robo&apos;s room · online
          </p>
          <h1 className="mt-5 max-w-2xl text-4xl leading-[1.1] font-semibold tracking-tight sm:text-5xl lg:text-6xl">
            From customer feedback to <span className="text-gradient">production-ready code.</span>
          </h1>
          <p className="mt-5 max-w-xl text-lg leading-8 text-muted-foreground">
            Your AI engineering team handles the repetitive work. Your developers stay in control.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <LinkButton href="/signup" size="lg" className="h-11 px-5 text-base">
              Get Started
              <ArrowRight data-icon="inline-end" />
            </LinkButton>
            <LinkButton href="/product" size="lg" variant="outline" className="h-11 px-5 text-base">
              Explore Platform
            </LinkButton>
          </div>
          <ul className="mt-8 flex flex-wrap gap-x-6 gap-y-2 text-sm text-muted-foreground">
            {trust.map((item) => (
              <li key={item} className="inline-flex items-center gap-2">
                <ShieldCheck className="size-4 text-primary" aria-hidden />
                {item}
              </li>
            ))}
          </ul>
        </motion.div>
        <motion.div
          initial={reduce ? false : { opacity: 0, scale: 0.96 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.7, delay: 0.12, ease }}
        >
          <RoboScene />
        </motion.div>
      </div>
    </section>
  )
}
