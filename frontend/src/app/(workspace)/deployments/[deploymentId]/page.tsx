import { LoadingRows } from "@/components/feedback/states"
import { DeploymentDetailScreen } from "@/features/deployment/deployment-screens"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Deployment" }

export default function DeploymentPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <DeploymentDetailScreen />
    </Suspense>
  )
}
