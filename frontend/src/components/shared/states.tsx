import { ApiError } from "@/lib/api/errors"
import type { ReactNode } from "react"
import { RoboCharacter } from "@/components/mascot/robo"
import { Button } from "@/components/ui/button"
import { Skeleton } from "@/components/ui/skeleton"

export function describeError(error: unknown) {
  if (error instanceof ApiError) {
    if (error.code === "PROJECT_ACCESS_DENIED" || error.status === 403) {
      return { title: "You do not have access", message: error.message }
    }
    if (error.status === 401) {
      return { title: "Sign in required", message: error.message }
    }
    return { title: "Something went wrong", message: error.message }
  }
  return {
    title: "Network problem",
    message: "CodeRobo could not reach the API. Check that the backend is running, then retry.",
  }
}

export function LoadingRows() {
  return (
    <div className="grid gap-3" aria-busy="true" aria-live="polite">
      <p className="flex items-center gap-2 font-mono text-xs text-muted-foreground">
        <span className="text-primary">$</span> robo is on it
        <span className="cursor-blink h-3 w-1.5 bg-primary" aria-hidden />
      </p>
      <Skeleton className="h-20 w-full" />
      <Skeleton className="h-20 w-full" />
      <Skeleton className="h-20 w-full" />
    </div>
  )
}

export function ErrorState({ error, onRetry }: { error: unknown; onRetry: () => void }) {
  const copy = describeError(error)
  return (
    <div className="rounded-xl border border-border bg-card px-5 py-8 text-center">
      <RoboCharacter state="error" className="mx-auto mb-3 w-16" />
      <h2 className="text-base font-medium">{copy.title}</h2>
      <p className="mx-auto mt-2 max-w-md text-sm text-muted-foreground">{copy.message}</p>
      <Button type="button" className="mt-4" onClick={onRetry}>
        Retry
      </Button>
    </div>
  )
}

export function EmptyState({ title, body, action }: { title: string; body: string; action?: ReactNode }) {
  return (
    <div className="rounded-xl border border-dashed border-border bg-card px-5 py-10 text-center">
      <RoboCharacter state="idle" className="mx-auto mb-3 w-16" />
      <h2 className="text-base font-medium">{title}</h2>
      <p className="mx-auto mt-2 max-w-md text-sm text-muted-foreground">{body}</p>
      {action ? <div className="mt-4">{action}</div> : null}
    </div>
  )
}

export function RefreshNote({ active }: { active: boolean }) {
  if (!active) return null
  return <p className="text-xs text-muted-foreground">Refreshing</p>
}
