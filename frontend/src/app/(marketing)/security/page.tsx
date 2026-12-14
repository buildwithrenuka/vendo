import { FinalCta, SecuritySection } from "@/components/marketing/sections/trust"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Security" }

export default function SecurityPage() {
  return (
    <div className="pt-8">
      <SecuritySection />
      <FinalCta />
    </div>
  )
}
