import { LoadingRows } from "@/components/feedback/states"
import { GithubCallbackScreen } from "@/features/github/github-callback-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Connecting GitHub" }

export default function GithubCallbackPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <GithubCallbackScreen />
    </Suspense>
  )
}
