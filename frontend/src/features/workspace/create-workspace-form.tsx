"use client"

import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { createWorkspace } from "@/lib/api/endpoints/workspaces"
import { ApiError } from "@/lib/api/errors"
import { queryKeys } from "@/lib/api/query-keys"
import { useSelection } from "@/features/workspace/selection"
import { zodResolver } from "@hookform/resolvers/zod"
import { useMutation, useQueryClient } from "@tanstack/react-query"
import { useRouter } from "next/navigation"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z.object({
  name: z.string().trim().min(2, "Enter a workspace name.").max(80),
  slug: z
    .string()
    .trim()
    .regex(/^[a-z0-9]+(?:-[a-z0-9]+)*$/, "Use lowercase letters, numbers, and hyphens.")
    .or(z.literal("")),
})

type Values = z.infer<typeof schema>

export function CreateWorkspaceForm() {
  const router = useRouter()
  const queryClient = useQueryClient()
  const { setWorkspaceId } = useSelection()
  const form = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { name: "", slug: "" } })
  const mutation = useMutation({
    mutationFn: (values: Values) => createWorkspace({ name: values.name, slug: values.slug || undefined }),
    onSuccess: async (result) => {
      setWorkspaceId(result.data.id)
      await queryClient.invalidateQueries({ queryKey: queryKeys.workspaces.all })
      router.push(`/workspaces/${result.data.id}/dashboard`)
    },
  })

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Create a workspace</CardTitle>
        <CardDescription>You become the workspace owner. A workspace does not by itself grant project access.</CardDescription>
      </CardHeader>
      <CardContent>
        <form className="grid gap-4" onSubmit={form.handleSubmit((values) => mutation.mutate(values))}>
          <div className="grid gap-1.5">
            <Label htmlFor="name">Workspace name</Label>
            <Input id="name" {...form.register("name")} />
            {form.formState.errors.name ? <p className="text-xs text-destructive">{form.formState.errors.name.message}</p> : null}
          </div>
          <div className="grid gap-1.5">
            <Label htmlFor="slug">Slug</Label>
            <Input id="slug" placeholder="optional" {...form.register("slug")} />
            {form.formState.errors.slug ? <p className="text-xs text-destructive">{form.formState.errors.slug.message}</p> : null}
          </div>
          {mutation.isError ? (
            <Alert>{mutation.error instanceof ApiError ? mutation.error.message : "The workspace could not be created."}</Alert>
          ) : null}
          <Button type="submit" disabled={mutation.isPending}>
            {mutation.isPending ? "Creating" : "Create workspace"}
          </Button>
        </form>
      </CardContent>
    </Card>
  )
}
