"use client"

import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { authClient } from "@/lib/auth-client"
import { zodResolver } from "@hookform/resolvers/zod"
import Link from "next/link"
import { useRouter, useSearchParams } from "next/navigation"
import { useState, type FormEvent } from "react"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z.object({
  email: z.email("Enter your work email."),
  password: z.string().min(8, "Use at least 8 characters."),
})

type Values = z.infer<typeof schema>

export function LoginForm() {
  const router = useRouter()
  const searchParams = useSearchParams()
  const resetToken = searchParams.get("token")
  const [forgot, setForgot] = useState(false)
  const [resetPassword, setResetPassword] = useState("")
  const [confirmPassword, setConfirmPassword] = useState("")
  const [serverError, setServerError] = useState("")
  const [notice, setNotice] = useState("")
  const [pending, setPending] = useState(false)
  const form = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: { email: "", password: "" },
  })

  async function signIn(values: Values) {
    setServerError("")
    try {
      const result = await authClient.signIn.email({ email: values.email, password: values.password })
      if (result.error) {
        setServerError(result.error.message ?? "Sign in failed. Check your email and password.")
        return
      }
      router.replace("/projects")
      router.refresh()
    } catch {
      setServerError("Sign in failed. Please try again.")
    }
  }

  async function requestPasswordReset() {
    setServerError("")
    setNotice("")
    if (!(await form.trigger("email"))) return

    setPending(true)
    try {
      const result = await authClient.requestPasswordReset({
        email: form.getValues("email"),
        redirectTo: `${window.location.origin}/login`,
      })
      if (result.error) {
        setServerError(result.error.message ?? "The reset link could not be sent.")
      } else {
        setNotice("If an account exists for this address, a password reset link will be sent.")
      }
    } catch {
      setServerError("The reset link could not be sent. Please try again.")
    } finally {
      setPending(false)
    }
  }

  async function submitPasswordReset(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    setServerError("")
    if (!resetToken || resetPassword.length < 8 || resetPassword !== confirmPassword) {
      setServerError(
        !resetToken
          ? "This password reset link is invalid or has expired."
          : resetPassword.length < 8
            ? "Use at least 8 characters."
            : "Passwords do not match.",
      )
      return
    }

    setPending(true)
    try {
      const result = await authClient.resetPassword({ newPassword: resetPassword, token: resetToken })
      if (result.error) {
        setServerError(result.error.message ?? "The password could not be reset. Request a new link and try again.")
        return
      }
      router.replace("/login?passwordReset=1")
    } catch {
      setServerError("The password could not be reset. Request a new link and try again.")
    } finally {
      setPending(false)
    }
  }

  if (resetToken || searchParams.get("error")) {
    return (
      <Card className="w-full max-w-md">
        <CardHeader>
          <CardTitle className="text-xl">Choose a new password</CardTitle>
          <CardDescription>Use at least 8 characters for your new password.</CardDescription>
        </CardHeader>
        <CardContent>
          {resetToken ? (
            <form className="grid gap-4" onSubmit={submitPasswordReset}>
              <div className="grid gap-1.5">
                <Label htmlFor="new-password">New password</Label>
                <Input
                  id="new-password"
                  type="password"
                  autoComplete="new-password"
                  minLength={8}
                  required
                  value={resetPassword}
                  onChange={(event) => setResetPassword(event.target.value)}
                />
              </div>
              <div className="grid gap-1.5">
                <Label htmlFor="confirm-new-password">Confirm new password</Label>
                <Input
                  id="confirm-new-password"
                  type="password"
                  autoComplete="new-password"
                  minLength={8}
                  required
                  value={confirmPassword}
                  onChange={(event) => setConfirmPassword(event.target.value)}
                />
              </div>
              {serverError ? <Alert>{serverError}</Alert> : null}
              <Button type="submit" disabled={pending}>
                {pending ? "Updating password" : "Update password"}
              </Button>
            </form>
          ) : (
            <div className="grid gap-4">
              <Alert>This password reset link is invalid or has expired. Request a new link to continue.</Alert>
              <Button type="button" variant="outline" onClick={() => router.replace("/login")}>Return to sign in</Button>
            </div>
          )}
        </CardContent>
      </Card>
    )
  }

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Sign in</CardTitle>
        <CardDescription>Use your work email. There is no role to pick here.</CardDescription>
      </CardHeader>
      <CardContent>
        <form
          className="grid gap-4"
          onSubmit={
            forgot
              ? (event) => {
                  event.preventDefault()
                  void requestPasswordReset()
                }
              : form.handleSubmit(signIn)
          }
        >
          <div className="grid gap-1.5">
            <Label htmlFor="email">Email</Label>
            <Input id="email" type="email" autoComplete="email" {...form.register("email")} />
            {form.formState.errors.email ? <p className="text-xs text-destructive">{form.formState.errors.email.message}</p> : null}
          </div>
          {!forgot ? (
            <div className="grid gap-1.5">
              <Label htmlFor="password">Password</Label>
              <Input id="password" type="password" autoComplete="current-password" {...form.register("password")} />
              {form.formState.errors.password ? (
                <p className="text-xs text-destructive">{form.formState.errors.password.message}</p>
              ) : null}
            </div>
          ) : null}
          <button
            type="button"
            className="justify-self-start text-xs text-primary"
            onClick={() => {
              setForgot(!forgot)
              setServerError("")
              setNotice("")
            }}
          >
            {forgot ? "Back to sign in" : "Forgot password"}
          </button>
          {notice ? <Alert>{notice}</Alert> : null}
          {serverError ? <Alert>{serverError}</Alert> : null}
          {serverError.toLowerCase().includes("verify") ? (
            <Link
              href={`/verify-email?email=${encodeURIComponent(form.getValues("email"))}`}
              className="text-sm text-primary"
            >
              Resend verification email
            </Link>
          ) : null}
          <Button type="submit" disabled={form.formState.isSubmitting || pending}>
            {forgot ? (pending ? "Sending reset link" : "Send password reset link") : "Sign in"}
          </Button>
          <p className="text-sm text-muted-foreground">
            New to CodeRobo?{" "}
            <Link href="/signup" className="text-primary">
              Create an account
            </Link>
          </p>
          {searchParams.get("passwordReset") === "1" ? <Alert>Password updated. Sign in with your new password.</Alert> : null}
        </form>
      </CardContent>
    </Card>
  )
}
