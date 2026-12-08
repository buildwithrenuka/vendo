import { AppShell } from "@/components/layout/app-shell"
import { SelectionProvider } from "@/features/workspace/selection"
import type { ReactNode } from "react"

export default function WorkspaceLayout({ children }: { children: ReactNode }) {
  return (
    <SelectionProvider>
      <AppShell>{children}</AppShell>
    </SelectionProvider>
  )
}
