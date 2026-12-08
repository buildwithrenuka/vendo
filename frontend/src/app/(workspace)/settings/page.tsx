import { SettingsScreen } from "@/features/workspace/settings-screen"
import type { Metadata } from "next"

export const metadata: Metadata = { title: "Settings" }

export default function SettingsPage() {
  return <SettingsScreen />
}
