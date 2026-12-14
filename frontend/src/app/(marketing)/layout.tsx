import { MarketingFooter, MarketingHeader } from "@/components/layout/marketing-chrome"
import { RoboWalker } from "@/components/mascot/robo-walker"
import type { ReactNode } from "react"

export default function MarketingLayout({ children }: { children: ReactNode }) {
  return (
    <div className="room-wall flex min-h-full flex-1 flex-col">
      <MarketingHeader />
      <div className="flex-1">{children}</div>
      <MarketingFooter />
      <RoboWalker />
    </div>
  )
}
