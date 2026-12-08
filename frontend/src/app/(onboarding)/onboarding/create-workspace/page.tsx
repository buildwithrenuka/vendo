import { CreateWorkspaceForm } from "@/features/workspace/create-workspace-form"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Create workspace" }

export default function CreateWorkspacePage() {
  return <CreateWorkspaceForm />
}
