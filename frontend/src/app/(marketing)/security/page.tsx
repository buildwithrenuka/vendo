import { SecuritySection } from "@/components/marketing/sections"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Security" }

export default function SecurityPage() {
  return (
    <div className="pt-8">
      <SecuritySection />
    </div>
  )
}
