"use client"

import { LoadingRows } from "@/components/feedback/states"
import { Alert } from "@/components/ui/alert"
import { LinkButton } from "@/components/ui/button"
import { completeGithubInstall } from "@/lib/api/endpoints/github"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { useMutation, useQueryClient } from "@tanstack/react-query"
import { useRouter, useSearchParams } from "next/navigation"
import { useEffect, useRef } from "react"

export function GithubCallbackScreen() {
  const params = useSearchParams()
  const router = useRouter()
  const queryClient = useQueryClient()
  const started = useRef(false)
  const installationId = Number(params.get("installation_id"))
  const state = params.get("state") ?? ""
  const valid = Number.isInteger(installationId) && installationId > 0 && state.length > 0

  const complete = useMutation({
    mutationFn: () => completeGithubInstall({ installationId, state }),
    onSuccess: async (result) => {
      const projectId = result.data.projectId
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.github(projectId) })
      router.replace(`/projects/${projectId}`)
    },
  })

  useEffect(() => {
    if (valid && !started.current) {
      started.current = true
      complete.mutate()
    }
  }, [valid, complete])

  if (!valid) {
    return (
      <div className="mx-auto grid max-w-md gap-4">
        <Alert>This page needs the link GitHub sends after you install the app. Start the install again from a project page.</Alert>
        <LinkButton href="/projects">Back to projects</LinkButton>
      </div>
    )
  }
  if (complete.isError) {
    return (
      <div className="mx-auto grid max-w-md gap-4">
        <Alert>{complete.error instanceof ApiError ? complete.error.message : "The GitHub App install could not be finished."}</Alert>
        <LinkButton href="/projects">Back to projects</LinkButton>
      </div>
    )
  }
  return <LoadingRows />
}
