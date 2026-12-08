import { LoadingRows } from "@/components/feedback/states"
import { WorkbenchScreen } from "@/features/planning/workbench-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "AI workbench" }

export default function WorkbenchPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <WorkbenchScreen />
    </Suspense>
  )
}
