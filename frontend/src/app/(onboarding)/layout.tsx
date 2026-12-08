import { FocusFrame } from "@/components/layout/focus-frame"
import { SelectionProvider } from "@/features/workspace/selection"
import type { ReactNode } from "react"

export default function OnboardingLayout({ children }: { children: ReactNode }) {
  return (
    <SelectionProvider>
      <FocusFrame>{children}</FocusFrame>
    </SelectionProvider>
  )
}
