import { FocusFrame } from "@/components/layout/focus-frame"
import { SelectionProvider } from "@/features/workspace/selection"
import { auth } from "@/lib/auth"
import { headers } from "next/headers"
import { redirect } from "next/navigation"
import { Suspense } from "react"
import type { ReactNode } from "react"
import { LoadingRows } from "@/components/feedback/states"

export default function OnboardingLayout({ children }: { children: ReactNode }) {
  return (
    <Suspense fallback={<LoadingRows />}>
      <ProtectedOnboarding>{children}</ProtectedOnboarding>
    </Suspense>
  )
}

async function ProtectedOnboarding({ children }: { children: ReactNode }) {
  const session = await auth.api.getSession({ headers: await headers() })
  if (!session?.user.emailVerified) {
    redirect("/login")
  }

  return (
    <SelectionProvider>
      <FocusFrame>{children}</FocusFrame>
    </SelectionProvider>
  )
}
