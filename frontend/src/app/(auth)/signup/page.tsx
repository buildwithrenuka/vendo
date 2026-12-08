import { SignupForm } from "@/features/authentication/signup-form"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Create account" }

export default function SignupPage() {
  return <SignupForm />
}
