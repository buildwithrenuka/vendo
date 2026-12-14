import type { Metadata } from "next"
import { JetBrains_Mono } from "next/font/google"
import { AppProviders } from "@/providers/app-providers"
import "./globals.css"

const jetbrains = JetBrains_Mono({
  variable: "--font-jetbrains",
  subsets: ["latin"],
})

export const metadata: Metadata = {
  title: {
    default: "CodeRobo",
    template: "%s · CodeRobo",
  },
  description: "From customer feedback to production-ready code. Developers stay in control.",
}

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      suppressHydrationWarning
      className={`${jetbrains.variable} h-full antialiased`}
    >
      <body className="flex min-h-full flex-col">
        <AppProviders>{children}</AppProviders>
      </body>
    </html>
  )
}
