import { LoadingRows } from "@/components/feedback/states"
import { FeedbackListScreen } from "@/features/feedback/feedback-list-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Feedback" }

export default function FeedbackPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <FeedbackListScreen />
    </Suspense>
  )
}
