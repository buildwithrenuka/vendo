export type ApiMeta = {
  requestId: string
  page?: number
  size?: number
  totalElements?: number
  totalPages?: number
}

export type ApiSuccess<T> = {
  data: T
  meta: ApiMeta
}

export type ApiErrorBody = {
  code: string
  message: string
  timestamp: string
}

export class ApiError extends Error {
  readonly status: number
  readonly code: string

  constructor(status: number, code: string, message: string) {
    super(message)
    this.name = "ApiError"
    this.status = status
    this.code = code
  }
}

type RequestOptions = {
  method?: string
  body?: unknown
  signal?: AbortSignal
}

const API_ROOT = "/api/v1"

export async function apiRequest<T>(path: string, options: RequestOptions = {}): Promise<ApiSuccess<T>> {
  const headers = new Headers({ Accept: "application/json" })
  if (options.body !== undefined) {
    headers.set("Content-Type", "application/json")
  }
  const response = await fetch(`${API_ROOT}${path}`, {
    method: options.method ?? (options.body === undefined ? "GET" : "POST"),
    headers,
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
    signal: options.signal,
  })
  if (response.status === 204) {
    return { data: undefined as T, meta: { requestId: response.headers.get("X-Request-Id") ?? "" } }
  }
  const payload = (await response.json()) as ApiSuccess<T> | ApiErrorBody
  if (!response.ok) {
    const error = payload as ApiErrorBody
    throw new ApiError(response.status, error.code ?? "REQUEST_FAILED", error.message ?? "Request failed.")
  }
  return payload as ApiSuccess<T>
}

export function pageQuery(page = 0, size = 20): string {
  return `page=${page}&size=${size}`
}
