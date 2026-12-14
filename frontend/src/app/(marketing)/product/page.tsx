import { Agents, DashboardPreview, Integrations, ProductIntro } from "@/components/marketing/sections/product"
import { FinalCta } from "@/components/marketing/sections/trust"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Product" }

export default function ProductPage() {
  return (
    <div className="pt-8">
      <ProductIntro />
      <Agents />
      <DashboardPreview />
      <Integrations />
      <FinalCta />
    </div>
  )
}
