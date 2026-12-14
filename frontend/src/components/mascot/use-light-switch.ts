"use client"

import { useReducedMotion } from "framer-motion"
import { useTheme } from "next-themes"
import { useCallback, useEffect, useRef, useState, useSyncExternalStore } from "react"

export type LightFlip = "walk" | "press" | "back" | null

// The room light is the theme: Robo walks to the wall switch and flips it.
// Any toggle button can fire "robo:toggle-light"; whoever shows Robo handles it.
export function useLightSwitch() {
  const reduce = useReducedMotion()
  const { resolvedTheme, setTheme } = useTheme()
  // The theme is unknown on the server, so only trust it after hydration
  const mounted = useSyncExternalStore(
    () => () => {},
    () => true,
    () => false,
  )
  const dark = mounted && resolvedTheme === "dark"
  const [flip, setFlip] = useState<LightFlip>(null)
  const timers = useRef<number[]>([])

  const flipLight = useCallback(() => {
    const next = dark ? "light" : "dark"
    if (reduce) {
      setTheme(next)
      return
    }
    if (flip) return
    setFlip("walk")
    const at = (ms: number, fn: () => void) => timers.current.push(window.setTimeout(fn, ms))
    at(850, () => setFlip("press"))
    at(1250, () => setTheme(next))
    at(1800, () => setFlip("back"))
    at(2700, () => setFlip(null))
  }, [dark, flip, reduce, setTheme])

  const flipRef = useRef(flipLight)
  useEffect(() => {
    flipRef.current = flipLight
  })

  useEffect(() => {
    const onToggle = (event: Event) => {
      const detail = (event as CustomEvent<{ handled: boolean }>).detail
      detail.handled = true
      flipRef.current()
    }
    window.addEventListener("robo:toggle-light", onToggle)
    const pending = timers.current
    return () => {
      window.removeEventListener("robo:toggle-light", onToggle)
      pending.forEach((id) => window.clearTimeout(id))
    }
  }, [])

  return { dark, flip, flipLight, reduce }
}
