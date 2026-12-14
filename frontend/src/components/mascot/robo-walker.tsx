"use client"

import { RoboCharacter, type RoboState } from "@/components/mascot/robo"
import { motion, useMotionValueEvent, useReducedMotion, useScroll, useSpring, useTransform } from "framer-motion"
import { useRef, useState } from "react"

const steps = [
  { from: 0, text: "Reading new customer feedback…", state: "scanning" },
  { from: 0.18, text: "Tagging bugs, merging duplicates", state: "thinking" },
  { from: 0.38, text: "Drafting a plan for you to approve", state: "thinking" },
  { from: 0.58, text: "Coding in an isolated sandbox…", state: "working" },
  { from: 0.78, text: "Tests green. PR opened ✓ you merge", state: "dancing" },
] as const satisfies readonly { from: number; text: string; state: RoboState }[]

export function RoboWalker() {
  const reduce = useReducedMotion()
  const { scrollYProgress } = useScroll()
  const smooth = useSpring(scrollYProgress, { stiffness: 60, damping: 20, mass: 0.6 })
  const left = useTransform(smooth, [0, 1], ["2%", "88%"])
  const [walking, setWalking] = useState(false)
  const [facing, setFacing] = useState(1)
  const last = useRef(0)
  const timer = useRef<number | undefined>(undefined)
  const [progress, setProgress] = useState(0)

  useMotionValueEvent(scrollYProgress, "change", (value) => {
    if (value !== last.current) setFacing(value > last.current ? 1 : -1)
    last.current = value
    setProgress(value)
    setWalking(true)
    window.clearTimeout(timer.current)
    timer.current = window.setTimeout(() => setWalking(false), 220)
  })

  if (reduce) return null

  const step = [...steps].reverse().find((item) => progress >= item.from) ?? steps[0]
  const state: RoboState = walking ? "walking" : step.state

  return (
    <motion.div className="pointer-events-none fixed bottom-3 z-30 hidden w-14 md:block" style={{ left }} aria-hidden>
      <div className={`absolute bottom-[calc(100%+4px)] w-max max-w-56 ${progress < 0.5 ? "left-0" : "right-0"} rounded-lg border border-border bg-card/95 px-2.5 py-1.5 font-mono text-[11px] text-foreground shadow-lg backdrop-blur`}>
        <span className="text-primary">$</span> {step.text}
      </div>
      <div style={{ transform: `scaleX(${facing})` }}>
        <RoboCharacter state={state} className="w-full drop-shadow-lg" />
      </div>
    </motion.div>
  )
}
