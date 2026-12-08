import { LoadingRows } from "@/components/feedback/states"
import { EditorScreen } from "@/features/editor/editor-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Code studio" }

export default function EditorPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <EditorScreen />
    </Suspense>
  )
}
