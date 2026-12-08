"use client"

import { LinkButton } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { useSearchParams } from "next/navigation"

export function VerifyEmailScreen() {
  const email = useSearchParams().get("email")
  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Check your email</CardTitle>
        <CardDescription>
          {email ? `Confirm ${email} to finish account setup.` : "Confirm your work email to finish account setup."}
        </CardDescription>
      </CardHeader>
      <CardContent className="grid gap-4">
        <p className="text-sm leading-6 text-muted-foreground">
          Email delivery is not connected yet, so no message is sent. When it is, this page is where the verification link returns.
        </p>
        <LinkButton href="/onboarding/create-workspace">Continue to workspace</LinkButton>
      </CardContent>
    </Card>
  )
}
