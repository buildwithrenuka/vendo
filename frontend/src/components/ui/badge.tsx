import { cn } from "@/lib/utils"
import type { ComponentProps } from "react"

export function Badge({ className, ...props }: ComponentProps<"span">) {
  return (
    <span
      className={cn(
        "inline-flex items-center rounded-md border border-border bg-muted px-2 py-0.5 text-xs font-medium text-foreground",
        className,
      )}
      {...props}
    />
  )
}
