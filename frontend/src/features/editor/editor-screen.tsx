"use client"

import { ErrorState, LoadingRows } from "@/components/feedback/states"
import { PageHeading } from "@/components/layout/page-heading"
import { RoboAssistant } from "@/components/mascot/robo"
import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { cancelExecution, getExecution, getFileContent, listExecutionFiles, listExecutionLogs, saveFileContent } from "@/lib/api/endpoints/work"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { humanize, roboStateForExecution } from "@/lib/constants/status"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import { useParams } from "next/navigation"
import { useState } from "react"

export function EditorScreen() {
  const executionId = useParams<{ executionId: string }>().executionId
  const queryClient = useQueryClient()
  const [path, setPath] = useState<string | null>(null)
  const [draft, setDraft] = useState("")
  const execution = useQuery({
    queryKey: queryKeys.executions.detail(executionId),
    queryFn: ({ signal }) => getExecution(executionId, signal),
  })
  const files = useQuery({
    queryKey: queryKeys.executions.files(executionId),
    queryFn: ({ signal }) => listExecutionFiles(executionId, 0, 100, signal),
  })
  const logs = useQuery({
    queryKey: queryKeys.executions.logs(executionId),
    queryFn: ({ signal }) => listExecutionLogs(executionId, 0, 50, signal),
  })
  const content = useQuery({
    queryKey: [...queryKeys.executions.files(executionId), path],
    queryFn: ({ signal }) => getFileContent(executionId, path as string, signal),
    enabled: Boolean(path),
  })
  const save = useMutation({
    mutationFn: () => saveFileContent(executionId, path as string, draft),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.executions.files(executionId) })
      await queryClient.invalidateQueries({ queryKey: queryKeys.executions.diff(executionId) })
    },
  })
  const cancel = useMutation({
    mutationFn: () => cancelExecution(executionId),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.executions.detail(executionId) })
    },
  })

  if (execution.isPending) return <LoadingRows />
  if (execution.isError) return <ErrorState error={execution.error} onRetry={() => execution.refetch()} />
  const record = execution.data.data
  const shown = content.data?.data.content
  const value = content.data && draft === "" && path === content.data.data.path ? shown : draft

  return (
    <div className="mx-auto grid max-w-6xl gap-4">
      <PageHeading
        eyebrow={record.branchName || "Workspace"}
        title="Code studio"
        description={`${humanize(record.status)}. Edits are checked by the backend and kept for the pull request.`}
      />
      <RoboAssistant state={roboStateForExecution(record.status)} message="Developer edits stay in the workspace. Production is not reachable from this run." />
      <div className="grid min-h-[28rem] gap-3 lg:grid-cols-[16rem_1fr]">
        <aside className="rounded-xl border border-border bg-card p-3">
          <h2 className="px-2 text-xs font-medium text-muted-foreground">Files</h2>
          {files.isPending ? <p className="px-2 py-3 text-sm text-muted-foreground">Loading files</p> : null}
          {files.isError ? <p className="px-2 py-3 text-sm text-muted-foreground">Files could not be loaded.</p> : null}
          <ul className="mt-2 grid gap-1">
            {(files.data?.data ?? []).map((file) => (
              <li key={file.path}>
                <button
                  type="button"
                  className="w-full rounded-md px-2 py-1.5 text-left font-mono text-xs hover:bg-muted"
                  onClick={() => {
                    setPath(file.path)
                    setDraft("")
                  }}
                >
                  {file.path}
                  {file.developerEdited ? " · edited" : ""}
                </button>
              </li>
            ))}
          </ul>
          {(files.data?.data ?? []).length === 0 && !files.isPending ? (
            <p className="px-2 py-3 text-sm text-muted-foreground">No files in this execution yet.</p>
          ) : null}
        </aside>
        <section className="flex flex-col rounded-xl border border-border bg-card">
          <div className="flex items-center justify-between border-b border-border px-4 py-3">
            <p className="font-mono text-xs">{path || "Select a file"}</p>
            <div className="flex gap-2">
              <Button type="button" size="sm" variant="outline" onClick={() => cancel.mutate()} disabled={cancel.isPending}>
                Cancel run
              </Button>
              <Button type="button" size="sm" disabled={!path || save.isPending} onClick={() => save.mutate()}>
                Save
              </Button>
            </div>
          </div>
          <textarea
            className="min-h-80 flex-1 bg-transparent p-4 font-mono text-sm outline-none"
            value={path ? (content.isSuccess && draft === "" ? content.data.data.content : value ?? "") : ""}
            onChange={(event) => setDraft(event.target.value)}
            disabled={!path}
            spellCheck={false}
            aria-label="File contents"
          />
          {save.isError ? (
            <Alert className="m-3">{save.error instanceof ApiError ? save.error.message : "The file could not be saved."}</Alert>
          ) : null}
          {save.isSuccess ? <p className="px-4 pb-3 text-xs text-muted-foreground">Saved. The backend kept this as a developer edit.</p> : null}
        </section>
      </div>
      <section className="rounded-xl border border-border bg-card p-4">
        <h2 className="text-base font-medium">Execution logs</h2>
        {logs.isError ? <p className="mt-2 text-sm text-muted-foreground">Logs could not be loaded.</p> : null}
        {(logs.data?.data ?? []).length === 0 ? (
          <p className="mt-2 text-sm text-muted-foreground">No log lines yet.</p>
        ) : (
          <ul className="mt-3 grid gap-1 font-mono text-xs">
            {(logs.data?.data ?? []).map((log) => (
              <li key={log.id}>
                [{log.level}] {log.message}
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  )
}
