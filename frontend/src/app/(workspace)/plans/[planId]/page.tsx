import { LoadingRows } from "@/components/feedback/states"
import { PlanScreen } from "@/features/planning/plan-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Plan" }

export default function PlanPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <PlanScreen />
    </Suspense>
  )
}
