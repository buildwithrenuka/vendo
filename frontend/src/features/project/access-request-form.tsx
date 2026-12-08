"use client"

import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { Textarea } from "@/components/ui/textarea"
import { createAccessRequest } from "@/lib/api/endpoints/projects"
import { ApiError } from "@/lib/api/errors"
import { zodResolver } from "@hookform/resolvers/zod"
import { useMutation } from "@tanstack/react-query"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z.object({
  projectId: z.uuid("Enter the project id from the access link."),
  message: z.string().max(2000).optional(),
})

type Values = z.infer<typeof schema>

export function AccessRequestForm() {
  const form = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { projectId: "", message: "" } })
  const mutation = useMutation({
    mutationFn: (values: Values) => createAccessRequest(values.projectId, { message: values.message || undefined }),
  })

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Request project access</CardTitle>
        <CardDescription>An account does not open a project. Submit a request and wait for a project admin to approve it.</CardDescription>
      </CardHeader>
      <CardContent>
        {mutation.isSuccess ? (
          <Alert>Request submitted. You will see the project after it is approved.</Alert>
        ) : (
          <form className="grid gap-4" onSubmit={form.handleSubmit((values) => mutation.mutate(values))}>
            <div className="grid gap-1.5">
              <Label htmlFor="projectId">Project</Label>
              <Input id="projectId" {...form.register("projectId")} />
              {form.formState.errors.projectId ? (
                <p className="text-xs text-destructive">{form.formState.errors.projectId.message}</p>
              ) : null}
            </div>
            <div className="grid gap-1.5">
              <Label htmlFor="message">Message</Label>
              <Textarea id="message" {...form.register("message")} />
            </div>
            {mutation.isError ? (
              <Alert>{mutation.error instanceof ApiError ? mutation.error.message : "The request could not be sent."}</Alert>
            ) : null}
            <Button type="submit" disabled={mutation.isPending}>
              {mutation.isPending ? "Sending" : "Request access"}
            </Button>
          </form>
        )}
      </CardContent>
    </Card>
  )
}
