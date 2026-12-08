import { NextResponse } from "next/server"

const HOP_BY_HOP = ["connection", "keep-alive", "transfer-encoding", "upgrade", "host", "content-length"]

async function proxy(request: Request, path: string[]) {
  const origin = process.env.CODEROBO_API_ORIGIN ?? "http://localhost:8080"
  const incoming = new URL(request.url)
  const target = new URL(`/api/v1/${path.map(encodeURIComponent).join("/")}`, origin)
  target.search = incoming.search
  const headers = new Headers()
  request.headers.forEach((value, key) => {
    const name = key.toLowerCase()
    if (!HOP_BY_HOP.includes(name) && name !== "cookie") {
      headers.set(key, value)
    }
  })
  const hasBody = request.method !== "GET" && request.method !== "HEAD"
  const response = await fetch(target, {
    method: request.method,
    headers,
    body: hasBody ? await request.arrayBuffer() : undefined,
    cache: "no-store",
  })
  const outbound = new Headers(response.headers)
  HOP_BY_HOP.forEach((key) => outbound.delete(key))
  return new NextResponse(await response.arrayBuffer(), { status: response.status, headers: outbound })
}

type Context = { params: Promise<{ path: string[] }> }

export async function GET(request: Request, context: Context) {
  return proxy(request, (await context.params).path)
}

export async function POST(request: Request, context: Context) {
  return proxy(request, (await context.params).path)
}

export async function PATCH(request: Request, context: Context) {
  return proxy(request, (await context.params).path)
}

export async function PUT(request: Request, context: Context) {
  return proxy(request, (await context.params).path)
}

export async function DELETE(request: Request, context: Context) {
  return proxy(request, (await context.params).path)
}
