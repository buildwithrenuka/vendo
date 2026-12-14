"use client"

import { RoboCharacter, type RoboState } from "@/components/mascot/robo"
import { useLightSwitch } from "@/components/mascot/use-light-switch"
import { motion } from "framer-motion"
import { Lightbulb, LightbulbOff } from "lucide-react"
import { useEffect, useState } from "react"

const quips = [
  "It works on my machine.",
  "git push --force? Never.",
  "Tests first, then coffee.",
  "A human merges. Always.",
  "Have you tried a reboot?",
]

// Robo's corner of the room, docked in the sidebar. The wall switch is the theme toggle.
export function RoboCorner() {
  const { dark, flip, flipLight, reduce } = useLightSwitch()
  const [quip, setQuip] = useState(0)
  const [cheer, setCheer] = useState(false)

  useEffect(() => {
    const timer = window.setInterval(() => setQuip((value) => (value + 1) % quips.length), 6000)
    return () => window.clearInterval(timer)
  }, [])

  const state: RoboState = flip === "press" ? "welcome" : flip ? "walking" : cheer ? "dancing" : "idle"

  return (
    <div className="relative mt-auto h-36 overflow-hidden rounded-lg border border-sidebar-border bg-[var(--wall)]">
      <p className="absolute top-2 right-2 left-2 truncate font-mono text-[10px] text-muted-foreground">
        <span className="text-primary">$</span> {quips[quip]}
      </p>
      <button
        type="button"
        onClick={flipLight}
        aria-label={dark ? "Turn the room light on" : "Turn the room light off"}
        className="absolute right-4 bottom-9 z-20 flex h-10 w-6 cursor-pointer flex-col items-center justify-center gap-0.5 rounded-sm border-2 border-border bg-card shadow-md hover:border-primary"
      >
        {dark ? <LightbulbOff className="size-3 text-muted-foreground" aria-hidden /> : <Lightbulb className="size-3 text-chart-4" aria-hidden />}
        <span className={`h-3.5 w-2.5 rounded-sm bg-muted-foreground/50 transition-transform ${dark ? "translate-y-1" : "-translate-y-0.5"}`} aria-hidden />
      </button>
      <div className="floor baseboard absolute inset-x-0 bottom-0 h-8" aria-hidden />
      <motion.button
        type="button"
        aria-label="Cheer for Robo"
        className="absolute bottom-3 left-3 z-10 w-14 cursor-pointer"
        animate={{ x: reduce ? 0 : flip === "walk" || flip === "press" ? 128 : 0 }}
        transition={{ duration: 0.8, ease: "easeInOut" }}
        onClick={() => {
          setCheer(true)
          window.setTimeout(() => setCheer(false), 1800)
        }}
      >
        <RoboCharacter state={state} className="w-full" />
      </motion.button>
    </div>
  )
}
