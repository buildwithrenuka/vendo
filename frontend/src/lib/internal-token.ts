import "server-only"
import { createHmac } from "node:crypto"

export function issueInternalToken(subject: string, email: string, displayName: string) {
  const secret = process.env.CODEROBO_INTERNAL_TOKEN_SECRET ?? ""
  if (secret.length < 32) {
    throw new Error("CODEROBO_INTERNAL_TOKEN_SECRET must be at least 32 characters.")
  }

  const now = Math.floor(Date.now() / 1000)
  const header = Buffer.from(JSON.stringify({ alg: "HS256", typ: "JWT" })).toString("base64url")
  const payload = Buffer.from(
    JSON.stringify({
      iss: "coderobo-bff",
      aud: "coderobo-api",
      sub: subject,
      email,
      name: displayName,
      iat: now,
      exp: now + 300,
    }),
  ).toString("base64url")
  const signingInput = `${header}.${payload}`
  const signature = createHmac("sha256", secret).update(signingInput).digest("base64url")
  return `${signingInput}.${signature}`
}
