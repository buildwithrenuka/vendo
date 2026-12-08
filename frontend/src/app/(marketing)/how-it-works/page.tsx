import { HowItWorks } from "@/components/marketing/sections"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "How it works" }

export default function HowItWorksPage() {
  return (
    <div className="pt-8">
      <HowItWorks />
    </div>
  )
}
