import { ProductIntro } from "@/components/marketing/sections"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Product" }

export default function ProductPage() {
  return (
    <div className="pt-8">
      <ProductIntro />
    </div>
  )
}
