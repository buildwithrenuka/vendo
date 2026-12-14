import { BrandLink } from "@/components/layout/brand"
import { ThemeToggle } from "@/components/layout/theme-toggle"
import { RoboCharacter } from "@/components/mascot/robo"
import type { ReactNode } from "react"

export function FocusFrame({ children }: { children: ReactNode }) {
  return (
    <div className="room-wall relative flex min-h-full flex-1 flex-col overflow-hidden">
      <div className="string-lights pointer-events-none absolute inset-x-0 top-0" aria-hidden />
      <header className="relative flex items-center justify-between px-6 py-5">
        <BrandLink />
        <ThemeToggle />
      </header>
      <main className="relative flex flex-1 items-center justify-center px-4 py-8">{children}</main>
      <div className="baseboard floor relative h-14" aria-hidden>
        <div className="absolute bottom-full left-6 hidden w-20 sm:block">
          <p className="absolute -top-9 left-14 w-max rounded-lg border border-border bg-card px-2.5 py-1 font-mono text-[11px]">
            <span className="text-primary">$</span> welcome home
          </p>
          <RoboCharacter state="welcome" className="w-full translate-y-2" />
        </div>
      </div>
    </div>
  )
}
