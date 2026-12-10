"use client"

import { Alert } from "@/components/ui/alert"
import { Button, LinkButton } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { authClient } from "@/lib/auth-client"
import { useSearchParams } from "next/navigation"
import { useState } from "react"

export function VerifyEmailScreen() {
  const searchParams = useSearchParams()
  const [email, setEmail] = useState(searchParams.get("email") ?? "")
  const [message, setMessage] = useState("")
  const [error, setError] = useState("")
  const [pending, setPending] = useState(false)
  const verified = searchParams.get("verified") === "1"

  async function resendVerification() {
    setError("")
    setMessage("")
    setPending(true)
    try {
      const result = await authClient.sendVerificationEmail({
        email,
        callbackURL: "/verify-email?verified=1",
      })
      if (result.error) {
        setError(result.error.message ?? "The verification email could not be sent.")
      } else {
        setMessage("If this address has an unverified account, a new link will be sent.")
      }
    } catch {
      setError("The verification email could not be sent. Please try again.")
    } finally {
      setPending(false)
    }
  }

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">{verified ? "Email verified" : "Check your email"}</CardTitle>
        <CardDescription>
          {verified
            ? "Your CodeRobo account is ready."
            : email
              ? `Confirm ${email} to finish account setup.`
              : "Confirm your work email to finish account setup."}
        </CardDescription>
      </CardHeader>
      <CardContent className="grid gap-4">
        {verified ? (
          <LinkButton href="/projects">Continue to CodeRobo</LinkButton>
        ) : (
          <>
            <p className="text-sm leading-6 text-muted-foreground">
              Follow the verification link we sent you. You can request another link below.
            </p>
            <div className="grid gap-1.5">
              <Label htmlFor="verification-email">Email</Label>
              <Input
                id="verification-email"
                type="email"
                autoComplete="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                required
              />
            </div>
            {message ? <Alert>{message}</Alert> : null}
            {error ? <Alert>{error}</Alert> : null}
            <Button type="button" onClick={resendVerification} disabled={pending || !email}>
              {pending ? "Sending link" : "Resend verification email"}
            </Button>
            <LinkButton href="/login" variant="outline">Back to sign in</LinkButton>
          </>
        )}
      </CardContent>
    </Card>
  )
}
