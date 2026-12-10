import { AppShell } from "@/components/layout/app-shell"
import { SelectionProvider } from "@/features/workspace/selection"
import { auth } from "@/lib/auth"
import { headers } from "next/headers"
import { redirect } from "next/navigation"
import { Suspense, type ReactNode } from "react"
import { LoadingRows } from "@/components/feedback/states"

export default function WorkspaceLayout({ children }: { children: ReactNode }) {
  return (
    <Suspense fallback={<LoadingRows />}>
      <ProtectedWorkspace>{children}</ProtectedWorkspace>
    </Suspense>
  )
}

async function ProtectedWorkspace({ children }: { children: ReactNode }) {
  const session = await auth.api.getSession({ headers: await headers() })
  if (!session?.user.emailVerified) {
    redirect("/login")
  }

  return (
    <SelectionProvider>
      <AppShell>{children}</AppShell>
    </SelectionProvider>
  )
}
