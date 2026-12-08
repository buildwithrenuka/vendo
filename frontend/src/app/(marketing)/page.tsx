import { Agents, DashboardPreview, DeveloperControl, FinalCta, Hero, HowItWorks, Integrations, ProductIntro, SecuritySection } from "@/components/marketing/sections"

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
