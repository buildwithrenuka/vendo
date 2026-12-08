"use client"

import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { zodResolver } from "@hookform/resolvers/zod"
import Link from "next/link"
import { useRouter } from "next/navigation"
import { useState } from "react"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z.object({
  email: z.email("Enter your work email."),
  password: z.string().min(8, "Use at least 8 characters."),
})

type Values = z.infer<typeof schema>

export function LoginForm() {
  const router = useRouter()
  const [forgot, setForgot] = useState(false)
  const form = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: { email: "", password: "" },
  })

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Sign in</CardTitle>
        <CardDescription>Use your work email. There is no role to pick here.</CardDescription>
      </CardHeader>
      <CardContent>
        <form
          className="grid gap-4"
          onSubmit={form.handleSubmit(() => {
            router.push("/projects")
          })}
        >
          <div className="grid gap-1.5">
            <Label htmlFor="email">Email</Label>
            <Input id="email" type="email" autoComplete="email" {...form.register("email")} />
            {form.formState.errors.email ? <p className="text-xs text-destructive">{form.formState.errors.email.message}</p> : null}
          </div>
          <div className="grid gap-1.5">
            <Label htmlFor="password">Password</Label>
            <Input id="password" type="password" autoComplete="current-password" {...form.register("password")} />
            {form.formState.errors.password ? (
              <p className="text-xs text-destructive">{form.formState.errors.password.message}</p>
            ) : null}
          </div>
          <button type="button" className="justify-self-start text-xs text-primary" onClick={() => setForgot(true)}>
            Forgot password
          </button>
          {forgot ? (
            <Alert>
              Password reset is sent by the account service once email delivery is connected. You can continue into the local workspace from Sign in.
            </Alert>
          ) : null}
          <Button type="submit">Sign in</Button>
          <p className="text-sm text-muted-foreground">
            New to CodeRobo?{" "}
            <Link href="/signup" className="text-primary">
              Create an account
            </Link>
          </p>
          <p className="text-xs text-muted-foreground">
            Account sign-in is not connected yet. This environment continues as the local development identity.
          </p>
        </form>
      </CardContent>
    </Card>
  )
}
