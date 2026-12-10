"use client"

import { ErrorState, LoadingRows } from "@/components/feedback/states"
import { Alert } from "@/components/ui/alert"
import { Button, LinkButton } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { acceptInvitation, getInvitation } from "@/lib/api/endpoints/projects"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { humanize } from "@/lib/constants/status"
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query"
import { useSearchParams } from "next/navigation"

export function AcceptInvitationScreen() {
  const token = useSearchParams().get("token") ?? ""
  const queryClient = useQueryClient()
  const invitation = useQuery({
    queryKey: ["invitation", token],
    queryFn: ({ signal }) => getInvitation(token, signal),
    enabled: token.length > 0,
  })
  const accept = useMutation({
    mutationFn: () => acceptInvitation(token),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: queryKeys.projects.all })
    },
  })

  if (!token) {
    return (
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle className="text-xl">Invitation link required</CardTitle>
          <CardDescription>Open the link from your invitation email. It includes a one-time token.</CardDescription>
        </CardHeader>
      </Card>
    )
  }

  if (invitation.isPending) return <LoadingRows />
  if (invitation.isError) {
    if (invitation.error instanceof ApiError && invitation.error.status === 401) {
      return (
        <Card className="w-full max-w-md">
          <CardHeader>
            <CardTitle className="text-xl">Sign in to view this invitation</CardTitle>
            <CardDescription>After signing in or creating an account, return to this invitation link to accept it.</CardDescription>
          </CardHeader>
          <CardContent className="flex flex-wrap gap-2">
            <LinkButton href="/login">Sign in</LinkButton>
            <LinkButton href="/signup" variant="outline">Create account</LinkButton>
          </CardContent>
        </Card>
      )
    }
    return <ErrorState error={invitation.error} onRetry={() => invitation.refetch()} />
  }

  const preview = invitation.data.data
  const accepted = accept.data?.data

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Accept invitation</CardTitle>
        <CardDescription>
          {preview.email} is invited as {humanize(preview.role)}. Sign in with that email, then accept. The role is on the invitation, not chosen here.
        </CardDescription>
      </CardHeader>
      <CardContent className="grid gap-4">
        <p className="text-sm text-muted-foreground">Status: {humanize(preview.status)}</p>
        {accept.isError ? (
          <Alert>
            {accept.error instanceof ApiError ? accept.error.message : "The invitation could not be accepted."}
          </Alert>
        ) : null}
        {accepted ? (
          <LinkButton href={`/projects/${accepted.projectId}`}>Open project</LinkButton>
        ) : (
          <div className="flex flex-wrap gap-2">
            <Button type="button" onClick={() => accept.mutate()} disabled={accept.isPending || preview.status !== "PENDING"}>
              {accept.isPending ? "Accepting" : "Accept invitation"}
            </Button>
            <LinkButton href="/login" variant="outline">
              Sign in
            </LinkButton>
            <LinkButton href="/signup" variant="outline">
              Create account
            </LinkButton>
          </div>
        )}
      </CardContent>
    </Card>
  )
}
