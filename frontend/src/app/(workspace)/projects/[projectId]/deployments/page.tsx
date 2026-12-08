import { LoadingRows } from "@/components/feedback/states"
import { DeploymentListScreen } from "@/features/deployment/deployment-screens"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Deployments" }

export default function DeploymentsPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <DeploymentListScreen />
    </Suspense>
  )
}
