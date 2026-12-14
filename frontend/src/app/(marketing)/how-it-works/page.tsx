import { DeveloperControl, HowItWorks } from "@/components/marketing/sections/process"
import { FinalCta } from "@/components/marketing/sections/trust"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "How it works" }

export default function HowItWorksPage() {
  return (
    <div className="pt-8">
      <HowItWorks />
      <DeveloperControl />
      <FinalCta />
    </div>
  )
}
