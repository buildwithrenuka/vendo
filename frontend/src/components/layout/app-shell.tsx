"use client"

import { BrandLink } from "@/components/layout/brand"
import { RoboCorner } from "@/components/mascot/robo-corner"
import { ThemeToggle } from "@/components/layout/theme-toggle"
import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { useSelection } from "@/features/workspace/selection"
import { authClient } from "@/lib/auth-client"
import { listWorkspaces } from "@/lib/api/endpoints/workspaces"
import { queryKeys } from "@/lib/api/query-keys"
import { useQuery, useQueryClient } from "@tanstack/react-query"
import { AnimatePresence, motion, useReducedMotion } from "framer-motion"
import {
  Bot,
  FolderKanban,
  GitPullRequest,
  Inbox,
  LayoutDashboard,
  Menu,
  Rocket,
  Settings,
  X,
} from "lucide-react"
import Link from "next/link"
import { usePathname, useRouter } from "next/navigation"
import { Suspense, useState, type ComponentType, type ReactNode } from "react"

type Item = {
  href: string
  label: string
  icon: ComponentType<{ className?: string }>
  match: "exact" | "prefix"
}

function items(workspaceId: string | null, projectId: string | null): Item[] {
  const dashboard = workspaceId ? `/workspaces/${workspaceId}/dashboard` : "/onboarding/create-workspace"
  return [
    { href: dashboard, label: "Command center", icon: LayoutDashboard, match: "exact" },
    { href: "/projects", label: "Projects", icon: FolderKanban, match: "prefix" },
    {
      href: projectId ? `/projects/${projectId}/feedback` : "/projects",
      label: "Feedback",
      icon: Inbox,
      match: "prefix",
    },
    {
      href: projectId ? `/projects/${projectId}/ai-workbench` : "/projects",
      label: "AI workbench",
      icon: Bot,
      match: "prefix",
    },
    {
      href: projectId ? `/projects/${projectId}/pull-requests` : "/projects",
      label: "Pull requests",
      icon: GitPullRequest,
      match: "prefix",
    },
    {
      href: projectId ? `/projects/${projectId}/deployments` : "/projects",
      label: "Deployments",
      icon: Rocket,
      match: "prefix",
    },
    { href: "/settings", label: "Settings", icon: Settings, match: "exact" },
  ]
}

function ActiveMark({ href, match }: { href: string; match: "exact" | "prefix" }) {
  const pathname = usePathname()
  const projectHome = href === "/projects" && /^\/projects\/[^/]+$/.test(pathname)
  const active = match === "exact" ? pathname === href : pathname === href || pathname.startsWith(`${href}/`) || projectHome
  if (!active) return null
  return <span data-active="" className="sr-only">Current page</span>
}

function NavLinks({ onNavigate }: { onNavigate?: () => void }) {
  const { workspaceId, projectId } = useSelection()
  return (
    <nav className="grid gap-1" aria-label="Workspace">
      {items(workspaceId, projectId).map((item) => {
        const Icon = item.icon
        return (
          <Link
            key={item.label}
            href={item.href}
            onClick={onNavigate}
            className="flex items-center gap-2 rounded-md px-3 py-2 font-mono text-[13px] text-sidebar-foreground transition-colors hover:bg-sidebar-accent has-data-active:bg-sidebar-accent has-data-active:text-sidebar-accent-foreground has-data-active:shadow-[inset_3px_0_0_var(--chart-4)]"
          >
            <Icon className="size-4 text-primary" />
            {item.label}
            <Suspense fallback={null}>
              <ActiveMark href={item.href} match={item.match} />
            </Suspense>
          </Link>
        )
      })}
    </nav>
  )
}

function SidebarBody({ onNavigate }: { onNavigate?: () => void }) {
  return (
    <div className="flex h-full flex-col gap-6 px-3 py-4">
      <div className="px-2">
        <BrandLink href="/projects" />
      </div>
      <NavLinks onNavigate={onNavigate} />
      <RoboCorner />
    </div>
  )
}

function SignOutButton() {
  const router = useRouter()
  const queryClient = useQueryClient()
  const { clearSelection } = useSelection()
  const [error, setError] = useState(false)
  const [pending, setPending] = useState(false)

  return (
    <div className="flex items-center gap-2">
      {error ? <Alert>Could not sign out. Please try again.</Alert> : null}
      <Button
        type="button"
        variant="outline"
        size="sm"
        disabled={pending}
        onClick={async () => {
        setPending(true)
        setError(false)
        try {
          const result = await authClient.signOut()
          if (result.error) {
            setError(true)
            return
          }
          clearSelection()
          queryClient.clear()
          router.replace("/login")
          router.refresh()
        } catch {
          setError(true)
        } finally {
          setPending(false)
        }
        }}
      >
        {pending ? "Signing out" : "Sign out"}
      </Button>
    </div>
  )
}

function WorkspaceSwitcher() {
  const router = useRouter()
  const { workspaceId, setWorkspaceId } = useSelection()
  const workspaces = useQuery({
    queryKey: queryKeys.workspaces.all,
    queryFn: ({ signal }) => listWorkspaces(0, 50, signal),
  })
  const rows = workspaces.data?.data ?? []

  return (
    <label className="flex min-w-0 items-center gap-2 text-xs text-muted-foreground">
      <span className="hidden sm:inline">Workspace</span>
      <select
        className="h-8 max-w-56 truncate rounded-lg border border-border bg-card px-2 text-sm text-foreground"
        value={workspaceId ?? ""}
        aria-label="Workspace"
        onChange={(event) => {
          const id = event.target.value
          if (!id || id === workspaceId) return
          setWorkspaceId(id)
          router.push(`/workspaces/${id}/dashboard`)
        }}
      >
        <option value="">{workspaces.isPending ? "Loading" : "Select"}</option>
        {rows.map((workspace) => (
          <option key={workspace.id} value={workspace.id}>
            {workspace.name}
          </option>
        ))}
      </select>
    </label>
  )
}

function PageBody({ children }: { children: ReactNode }) {
  const pathname = usePathname()
  const reduce = useReducedMotion()
  return (
    <motion.main
      key={pathname}
      className="flex-1 px-4 py-6 sm:px-6 lg:px-8"
      initial={reduce ? false : { opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35, ease: [0.22, 1, 0.36, 1] }}
    >
      {children}
    </motion.main>
  )
}

export function AppShell({ children }: { children: ReactNode }) {
  const [open, setOpen] = useState(false)
  const reduce = useReducedMotion()

  return (
    <div className="room-wall flex min-h-full flex-1">
      <aside className="sticky top-0 hidden h-screen w-64 shrink-0 border-r-4 border-[var(--wood)] bg-sidebar lg:block">
        <SidebarBody />
      </aside>
      <AnimatePresence>
        {open ? (
          <motion.div
            className="fixed inset-0 z-40 lg:hidden"
            initial={reduce ? false : { opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={reduce ? undefined : { opacity: 0 }}
          >
            <button type="button" className="absolute inset-0 bg-black/50" aria-label="Close menu" onClick={() => setOpen(false)} />
            <motion.aside
              className="relative h-full w-72 border-r-4 border-[var(--wood)] bg-sidebar"
              initial={reduce ? false : { x: -24 }}
              animate={{ x: 0 }}
            >
              <div className="flex justify-end px-2 pt-2">
                <Button type="button" variant="ghost" size="icon" aria-label="Close menu" onClick={() => setOpen(false)}>
                  <X />
                </Button>
              </div>
              <SidebarBody onNavigate={() => setOpen(false)} />
            </motion.aside>
          </motion.div>
        ) : null}
      </AnimatePresence>
      <div className="flex min-w-0 flex-1 flex-col">
        <header className="sticky top-0 z-30 flex h-14 items-center justify-between gap-3 border-b border-border bg-background/90 px-4 backdrop-blur sm:px-6">
          <div className="flex items-center gap-2">
            <Button type="button" variant="ghost" size="icon" className="lg:hidden" aria-label="Open menu" onClick={() => setOpen(true)}>
              <Menu />
            </Button>
            <WorkspaceSwitcher />
          </div>
          <div className="flex items-center gap-2">
            <ThemeToggle />
            <SignOutButton />
          </div>
        </header>
        <PageBody>{children}</PageBody>
      </div>
    </div>
  )
}
