import { LoginForm } from "@/features/authentication/login-form"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Sign in" }

export default function LoginPage() {
  return <LoginForm />
}
