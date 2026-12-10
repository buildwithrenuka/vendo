import { betterAuth } from "better-auth"
import { Pool } from "pg"
import { sendAuthEmail } from "./auth-email"

const isProduction = process.env.NODE_ENV === "production"
const baseURL = process.env.BETTER_AUTH_URL ?? (isProduction ? "" : "http://localhost:3000")
const databaseUrl =
  process.env.BETTER_AUTH_DATABASE_URL ??
  (isProduction ? "" : "postgres://coderobo:coderobo@localhost:5432/coderobo")
const secret =
  process.env.BETTER_AUTH_SECRET ??
  (isProduction ? "" : "local-development-better-auth-secret-key-replace-before-deploying")

if (!baseURL || !databaseUrl || secret.length < 32) {
  throw new Error("BETTER_AUTH_URL, BETTER_AUTH_DATABASE_URL, and a 32-character BETTER_AUTH_SECRET are required.")
}

const database = new Pool({
  connectionString: databaseUrl,
  options: "-c search_path=coderobo_auth,public",
})

export const auth = betterAuth({
  appName: "CodeRobo",
  baseURL,
  secret,
  trustedOrigins: [baseURL],
  database,
  emailAndPassword: {
    enabled: true,
    requireEmailVerification: true,
    revokeSessionsOnPasswordReset: true,
    sendResetPassword: async ({ user, url }) => {
      await sendAuthEmail(user.email, "Reset your CodeRobo password", url)
    },
  },
  emailVerification: {
    sendOnSignUp: true,
    autoSignInAfterVerification: true,
    sendVerificationEmail: async ({ user, url }) => {
      await sendAuthEmail(user.email, "Verify your CodeRobo email", url)
    },
  },
})
