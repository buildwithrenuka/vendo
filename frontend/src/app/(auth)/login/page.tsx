import { LoginForm } from "@/features/authentication/login-form"
import type { Metadata } from "next"
import { Suspense } from "react"
import { LoadingRows } from "@/components/feedback/states"

export const metadata: Metadata = { title: "Sign in" }

export default function LoginPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <LoginForm />
    </Suspense>
  )
}
