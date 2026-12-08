import { LoadingRows } from "@/components/feedback/states"
import { DashboardScreen } from "@/features/workspace/dashboard-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Command center" }

export default function DashboardPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <DashboardScreen />
    </Suspense>
  )
}
