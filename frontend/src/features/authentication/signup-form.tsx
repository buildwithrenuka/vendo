"use client"

import { Alert } from "@/components/ui/alert"
import { Button } from "@/components/ui/button"
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card"
import { Input } from "@/components/ui/input"
import { Label } from "@/components/ui/label"
import { authClient } from "@/lib/auth-client"
import { zodResolver } from "@hookform/resolvers/zod"
import Link from "next/link"
import { useRouter } from "next/navigation"
import { useState } from "react"
import { useForm } from "react-hook-form"
import { z } from "zod"

const schema = z
  .object({
    name: z.string().trim().min(2, "Enter your name."),
    email: z.email("Enter a work email."),
    password: z.string().min(8, "Use at least 8 characters."),
    confirmPassword: z.string(),
  })
  .refine((value) => value.password === value.confirmPassword, {
    path: ["confirmPassword"],
    message: "Passwords do not match.",
  })

type Values = z.infer<typeof schema>

export function SignupForm() {
  const router = useRouter()
  const [serverError, setServerError] = useState("")
  const form = useForm<Values>({
    resolver: zodResolver(schema),
    defaultValues: { name: "", email: "", password: "", confirmPassword: "" },
  })

  return (
    <Card className="w-full max-w-md">
      <CardHeader>
        <CardTitle className="text-xl">Create your account</CardTitle>
        <CardDescription>Name, work email, and password. Access to a project comes later, by invitation or approval.</CardDescription>
      </CardHeader>
      <CardContent>
        <form
          className="grid gap-4"
          onSubmit={form.handleSubmit(async (values) => {
            setServerError("")
            try {
              const result = await authClient.signUp.email({
                name: values.name,
                email: values.email,
                password: values.password,
                callbackURL: "/verify-email?verified=1",
              })
              if (result.error) {
                setServerError(result.error.message ?? "Your account could not be created. Please try again.")
                return
              }
              router.push(`/verify-email?email=${encodeURIComponent(values.email)}`)
            } catch {
              setServerError("Your account could not be created. Please try again.")
            }
          })}
        >
          {(
            [
              ["name", "Name", "text", "name"],
              ["email", "Work email", "email", "email"],
              ["password", "Password", "password", "new-password"],
              ["confirmPassword", "Confirm password", "password", "new-password"],
            ] as const
          ).map(([name, label, type, autoComplete]) => (
            <div key={name} className="grid gap-1.5">
              <Label htmlFor={name}>{label}</Label>
              <Input id={name} type={type} autoComplete={autoComplete} {...form.register(name)} />
              {form.formState.errors[name] ? (
                <p className="text-xs text-destructive">{form.formState.errors[name]?.message}</p>
              ) : null}
            </div>
          ))}
          {serverError ? <Alert>{serverError}</Alert> : null}
          <Button type="submit" disabled={form.formState.isSubmitting}>
            {form.formState.isSubmitting ? "Creating account" : "Create account"}
          </Button>
          <p className="text-sm text-muted-foreground">
            Already have an account?{" "}
            <Link href="/login" className="text-primary">
              Sign in
            </Link>
          </p>
        </form>
      </CardContent>
    </Card>
  )
}
