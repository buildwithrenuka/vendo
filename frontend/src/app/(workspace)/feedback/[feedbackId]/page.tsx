import { LoadingRows } from "@/components/feedback/states"
import { FeedbackDetailScreen } from "@/features/feedback/feedback-detail-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Feedback" }

export default function FeedbackDetailPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <FeedbackDetailScreen />
    </Suspense>
  )
}
