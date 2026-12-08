import { LoadingRows } from "@/components/feedback/states"
import { AcceptInvitationScreen } from "@/features/invitation/accept-invitation-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Accept invitation" }

export default function AcceptInvitationPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <AcceptInvitationScreen />
    </Suspense>
  )
}
