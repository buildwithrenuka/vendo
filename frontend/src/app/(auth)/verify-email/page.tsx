import { LoadingRows } from "@/components/feedback/states"
import { VerifyEmailScreen } from "@/features/authentication/verify-email-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Verify email" }

export default function VerifyEmailPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <VerifyEmailScreen />
    </Suspense>
  )
}
