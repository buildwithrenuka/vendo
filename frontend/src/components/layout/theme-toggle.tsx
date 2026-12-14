"use client"

import { Button } from "@/components/ui/button"
import { Lightbulb, LightbulbOff } from "lucide-react"
import { useTheme } from "next-themes"
import { useSyncExternalStore } from "react"

export function ThemeToggle() {
  const { resolvedTheme, setTheme } = useTheme()
  const mounted = useSyncExternalStore(
    () => () => {},
    () => true,
    () => false,
  )

  const dark = mounted && resolvedTheme === "dark"

  return (
    <Button
      type="button"
      variant="outline"
      size="icon"
      aria-label={dark ? "Turn the room light on" : "Turn the room light off"}
      onClick={() => {
        // On pages with Robo's room, Robo flips the switch; elsewhere toggle directly
        const event = new CustomEvent("robo:toggle-light", { detail: { handled: false } })
        window.dispatchEvent(event)
        if (!event.detail.handled) setTheme(dark ? "light" : "dark")
      }}
    >
      {dark ? <LightbulbOff /> : <Lightbulb />}
    </Button>
  )
}
