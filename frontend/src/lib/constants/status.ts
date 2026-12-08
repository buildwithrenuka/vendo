export function customerStatus(status: string) {
  switch (status) {
    case "SUBMITTED":
      return { label: "Request Submitted" }
    case "UNDER_REVIEW":
      return { label: "Under Review" }
    case "INFORMATION_REQUIRED":
      return { label: "Under Review", detail: "More information requested" }
    case "APPROVED_FOR_DEVELOPMENT":
      return { label: "Accepted" }
    case "IN_DEVELOPMENT":
    case "IN_REVIEW":
    case "APPROVED_FOR_RELEASE":
      return { label: "In Development" }
    case "DEPLOYMENT_IN_PROGRESS":
      return { label: "Pending Deployment" }
    case "DEPLOYED":
      return { label: "Deployed" }
    case "CLOSED":
      return { label: "Closed" }
    default:
      return { label: humanize(status) }
  }
}

export function humanize(value: string) {
  return value
    .toLowerCase()
    .split("_")
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(" ")
}

export function roboStateForExecution(status: string | undefined) {
  switch (status) {
    case "PENDING":
    case "PROVISIONING":
      return "scanning" as const
    case "RUNNING":
    case "TESTING":
      return "working" as const
    case "WAITING_FOR_DEVELOPER":
      return "waiting" as const
    case "COMPLETED":
      return "success" as const
    case "FAILED":
    case "CANCELLED":
      return "error" as const
    default:
      return "idle" as const
  }
}
