"use client"

import { BrandLink } from "@/components/layout/brand"
import { ThemeToggle } from "@/components/layout/theme-toggle"
import { Button, LinkButton } from "@/components/ui/button"
import { AnimatePresence, motion, useReducedMotion } from "framer-motion"
import { Menu, X } from "lucide-react"
import Link from "next/link"
import { useState } from "react"

const links = [
  { href: "/product", label: "Product" },
  { href: "/how-it-works", label: "How it works" },
  { href: "/security", label: "Security" },
]

export function MarketingHeader() {
  const [open, setOpen] = useState(false)
  const reduce = useReducedMotion()
  return (
    <header className="sticky top-0 z-30 border-b border-border bg-background/90 backdrop-blur">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-4 sm:px-6">
        <BrandLink />
        <nav className="hidden items-center gap-6 text-sm text-muted-foreground md:flex" aria-label="Marketing">
          {links.map((link) => (
            <Link key={link.href} href={link.href} className="hover:text-foreground">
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
    <footer className="border-t border-border">
      <div className="mx-auto flex max-w-6xl flex-col gap-4 px-4 py-8 text-sm text-muted-foreground sm:flex-row sm:items-center sm:justify-between sm:px-6">
        <p>CodeRobo. Bridge the Gap.</p>
        <div className="flex gap-4">
          <Link href="/product">Product</Link>
          <Link href="/security">Security</Link>
          <Link href="/login">Sign in</Link>
        </div>
      </div>
    </footer>
  )
}
