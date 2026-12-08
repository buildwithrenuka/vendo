"use client"

import { PageHeading } from "@/components/layout/page-heading"
import { Button, LinkButton } from "@/components/ui/button"
import { useTheme } from "next-themes"

export function SettingsScreen() {
  const { theme, setTheme } = useTheme()
  return (
    <div className="mx-auto grid max-w-3xl gap-6">
      <PageHeading title="Settings" description="Profile, appearance, and the places this account can manage." />
      <section className="rounded-xl border border-border bg-card p-5">
        <h2 className="text-base font-medium">Appearance</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          {(["light", "dark", "system"] as const).map((value) => (
            <Button key={value} type="button" variant={theme === value ? "default" : "outline"} onClick={() => setTheme(value)}>
              {value === "system" ? "System" : value === "light" ? "Light" : "Dark"}
            </Button>
          ))}
        </div>
      </section>
      <section className="rounded-xl border border-border bg-card p-5">
        <h2 className="text-base font-medium">Account</h2>
        <p className="mt-2 text-sm text-muted-foreground">
          This environment uses the local development identity until Better Auth owns registration and sessions. Passwords are not stored by CodeRobo.
        </p>
      </section>
      <section className="rounded-xl border border-border bg-card p-5">
        <h2 className="text-base font-medium">Workspace and access</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          <LinkButton href="/onboarding/create-workspace" variant="outline">
            Create workspace
          </LinkButton>
          <LinkButton href="/onboarding/request-project-access" variant="outline">
            Request project access
          </LinkButton>
          <LinkButton href="/projects" variant="outline">
            Projects
          </LinkButton>
        </div>
      </section>
    </div>
  )
}
