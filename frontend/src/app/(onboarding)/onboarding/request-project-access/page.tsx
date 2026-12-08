import { AccessRequestForm } from "@/features/project/access-request-form"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Request access" }

export default function RequestAccessPage() {
  return <AccessRequestForm />
}
