import { BrandLink } from "@/components/layout/brand"
import { ThemeToggle } from "@/components/layout/theme-toggle"
import type { ReactNode } from "react"

export function FocusFrame({ children }: { children: ReactNode }) {
  return (
    <div className="flex min-h-full flex-1 flex-col">
      <header className="flex items-center justify-between px-6 py-5">
        <BrandLink />
        <ThemeToggle />
      </header>
      <main className="flex flex-1 items-center justify-center px-4 py-8">{children}</main>
    </div>
  )
}
