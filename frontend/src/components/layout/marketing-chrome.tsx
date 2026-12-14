"use client"

import { BrandLink } from "@/components/layout/brand"
import { ThemeToggle } from "@/components/layout/theme-toggle"
import { Button, LinkButton } from "@/components/ui/button"
import { AnimatePresence, motion, useReducedMotion } from "framer-motion"
import { Menu, X } from "lucide-react"
import Link from "next/link"
import { usePathname } from "next/navigation"
import { useState } from "react"

const links = [
  { href: "/product", label: "Product" },
  { href: "/how-it-works", label: "How it works" },
  { href: "/security", label: "Security" },
]

export function MarketingHeader() {
  const [open, setOpen] = useState(false)
  const reduce = useReducedMotion()
  const pathname = usePathname()
  return (
    <header className="sticky top-0 z-30 border-b border-border bg-background/80 backdrop-blur-md">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4 sm:px-6">
        <BrandLink />
        <nav className="hidden items-center gap-6 text-sm text-muted-foreground md:flex" aria-label="Marketing">
          {links.map((link) => (
            <Link
              key={link.href}
              href={link.href}
              aria-current={pathname === link.href ? "page" : undefined}
              className="transition-colors hover:text-foreground aria-[current=page]:font-medium aria-[current=page]:text-foreground"
            >
              {link.label}
            </Link>
          ))}
        </nav>
        <div className="flex items-center gap-2">
          <ThemeToggle />
          <LinkButton href="/login" variant="ghost" className="hidden sm:inline-flex">
            Sign in
          </LinkButton>
          <LinkButton href="/signup" className="hidden sm:inline-flex">
            Get Started
          </LinkButton>
          <Button type="button" variant="ghost" size="icon" className="md:hidden" aria-label="Open menu" onClick={() => setOpen((value) => !value)}>
            {open ? <X /> : <Menu />}
          </Button>
        </div>
      </div>
      <AnimatePresence>
        {open ? (
          <motion.nav
            className="grid gap-1 overflow-hidden border-t border-border px-4 md:hidden"
            aria-label="Marketing"
            initial={reduce ? false : { height: 0, opacity: 0 }}
            animate={{ height: "auto", opacity: 1 }}
            exit={reduce ? undefined : { height: 0, opacity: 0 }}
            transition={{ duration: 0.28, ease: [0.22, 1, 0.36, 1] }}
          >
            <div className="grid gap-1 py-3">
              {links.map((link) => (
                <Link key={link.href} href={link.href} className="rounded-lg px-2 py-2 text-sm" onClick={() => setOpen(false)}>
                  {link.label}
                </Link>
              ))}
              <Link href="/login" className="rounded-lg px-2 py-2 text-sm" onClick={() => setOpen(false)}>
                Sign in
              </Link>
              <Link href="/signup" className="rounded-lg px-2 py-2 text-sm" onClick={() => setOpen(false)}>
                Get Started
              </Link>
            </div>
          </motion.nav>
        ) : null}
      </AnimatePresence>
    </header>
  )
}

export function MarketingFooter() {
  return (
    <footer className="baseboard floor mt-8">
      <div className="mx-auto grid max-w-6xl gap-8 px-4 py-10 text-sm text-foreground/80 sm:px-6 md:grid-cols-[1.5fr_1fr_1fr]">
        <div className="grid content-start gap-3">
          <BrandLink />
          <p className="max-w-xs leading-6">Customer feedback becomes a reviewed pull request. A human approves the plan and the merge.</p>
        </div>
        <nav className="grid content-start gap-2" aria-label="Product">
          <p className="font-medium text-foreground">Product</p>
          {links.map((link) => (
            <Link key={link.href} href={link.href} className="transition-colors hover:text-foreground">
              {link.label}
            </Link>
          ))}
        </nav>
        <nav className="grid content-start gap-2" aria-label="Account">
          <p className="font-medium text-foreground">Account</p>
          <Link href="/login" className="transition-colors hover:text-foreground">
            Sign in
          </Link>
          <Link href="/signup" className="transition-colors hover:text-foreground">
            Create account
          </Link>
        </nav>
      </div>
      <div className="border-t border-black/20 bg-black/15">
        <p className="mx-auto max-w-6xl px-4 py-4 font-mono text-xs text-foreground/80 sm:px-6">Welcome home. CodeRobo, Bridge the Gap.</p>
      </div>
    </footer>
  )
}
