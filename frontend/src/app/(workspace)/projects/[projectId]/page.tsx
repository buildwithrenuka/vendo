import { LoadingRows } from "@/components/feedback/states"
import { ProjectScreen } from "@/features/project/project-screen"
import type { Metadata } from "next"
import { Suspense } from "react"

export const metadata: Metadata = { title: "Project" }

export default function ProjectPage() {
  return (
    <Suspense fallback={<LoadingRows />}>
      <ProjectScreen />
    </Suspense>
  )
}
