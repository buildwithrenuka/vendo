import { RoboCharacter } from "@/components/mascot/robo"
import Link from "next/link"

export function BrandLink({ href = "/" }: { href?: string }) {
  return (
    <Link href={href} className="inline-flex items-center gap-2 text-sm font-semibold tracking-tight">
      <RoboCharacter state="dancing" className="h-8 w-7" />
      CodeRobo
    </Link>
  )
}
