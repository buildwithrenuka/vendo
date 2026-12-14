import { Agents, DashboardPreview, Integrations, ProductIntro } from "@/components/marketing/sections/product"
import { DeveloperControl, HowItWorks } from "@/components/marketing/sections/process"
import { FinalCta, SecuritySection } from "@/components/marketing/sections/trust"
import { Hero } from "@/components/marketing/sections/hero"

export default function LandingPage() {
  return (
    <>
      <Hero />
      <ProductIntro />
      <HowItWorks />
      <Agents />
      <DeveloperControl />
      <DashboardPreview />
      <Integrations />
      <SecuritySection />
      <FinalCta />
    </>
  )
}
