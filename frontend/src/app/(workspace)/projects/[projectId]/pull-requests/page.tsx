import { LoadingRows } from "@/components/feedback/states"
import { PullRequestListScreen } from "@/features/pull-request/pull-request-screens"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Pull requests" }

export default function PullRequestsPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <PullRequestListScreen />
    </Suspense>
  )
}
