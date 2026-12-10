const RESEND_ENDPOINT = "https://api.resend.com/emails"

export async function sendAuthEmail(to: string, subject: string, url: string) {
  const apiKey = process.env.RESEND_API_KEY
  const isProduction = process.env.NODE_ENV === "production"
  const from = process.env.AUTH_EMAIL_FROM

  if (!apiKey) {
    if (isProduction) {
      throw new Error("RESEND_API_KEY must be configured to send authentication emails.")
    }

    console.info("[auth email] %s: %s", subject, url)
    return
  }

  if (isProduction && !from) {
    throw new Error("AUTH_EMAIL_FROM must be configured to send authentication emails.")
  }

  const response = await fetch(RESEND_ENDPOINT, {
    method: "POST",
    headers: {
      Authorization: `Bearer ${apiKey}`,
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      from: from ?? "CodeRobo <onboarding@resend.dev>",
      to: [to],
      subject,
      text: `${subject}\n\n${url}`,
    }),
  })

  if (!response.ok) {
    throw new Error(`Resend rejected the authentication email (${response.status}): ${await response.text()}`)
  }

  const { id } = (await response.json()) as { id?: string }
  console.info("[auth email] sent via Resend (id: %s) to %s: %s", id, to, subject)
}
