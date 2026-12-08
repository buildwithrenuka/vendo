import { FocusFrame } from "@/components/layout/focus-frame"
import type { ReactNode } from "react"

export default function AuthLayout({ children }: { children: ReactNode }) {
  return <FocusFrame>{children}</FocusFrame>
}
