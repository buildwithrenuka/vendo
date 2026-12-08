import { LoadingRows } from "@/components/feedback/states"
import { PullRequestDetailScreen } from "@/features/pull-request/pull-request-screens"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Pull request" }

export default function PullRequestPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <PullRequestDetailScreen />
    </Suspense>
  )
}
