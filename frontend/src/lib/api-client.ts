export interface ProblemDetailError {
  field: string
  message: string
}

export interface ProblemDetailPayload {
  type?: string
  title?: string
  status?: number
  detail?: string
  instance?: string
  code?: string
  errors?: ProblemDetailError[]
}

export class ApiError extends Error {
  readonly status: number
  readonly code?: string
  readonly errors?: ProblemDetailError[]

  constructor(status: number, message: string, code?: string, errors?: ProblemDetailError[]) {
    super(message)
    this.status = status
    this.code = code
    this.errors = errors
  }
}

const API_BASE = import.meta.env.VITE_API_BASE_URL ?? ''

let refreshInFlight: Promise<boolean> | null = null

async function tryRefreshSession(): Promise<boolean> {
  if (!refreshInFlight) {
    refreshInFlight = fetch(`${API_BASE}/api/v1/auth/refresh`, {
      method: 'POST',
      credentials: 'include',
    })
      .then((res) => res.ok)
      .catch(() => false)
      .finally(() => {
        refreshInFlight = null
      })
  }
  return refreshInFlight
}

export async function apiFetch<T>(
  path: string,
  options: RequestInit & { skipAuthRefresh?: boolean } = {},
): Promise<T> {
  const { skipAuthRefresh, headers, ...rest } = options
  const mergedHeaders = new Headers(headers)
  if (rest.body && !(rest.body instanceof FormData) && !mergedHeaders.has('Content-Type')) {
    mergedHeaders.set('Content-Type', 'application/json')
  }

  let response = await fetch(`${API_BASE}${path}`, {
    ...rest,
    headers: mergedHeaders,
    credentials: 'include',
  })

  if (response.status === 401 && !skipAuthRefresh && !path.startsWith('/api/v1/auth/')) {
    const refreshed = await tryRefreshSession()
    if (refreshed) {
      response = await fetch(`${API_BASE}${path}`, {
        ...rest,
        headers: mergedHeaders,
        credentials: 'include',
      })
    }
  }

  if (!response.ok) {
    let payload: ProblemDetailPayload | null = null
    try {
      payload = (await response.json()) as ProblemDetailPayload
    } catch {
      // Ignore non-JSON error bodies
    }
    const message =
      payload?.detail ||
      payload?.title ||
      `Request failed with status ${response.status}`
    throw new ApiError(response.status, message, payload?.code, payload?.errors)
  }

  if (response.status === 204) {
    return undefined as T
  }

  const text = await response.text()
  if (!text) {
    return undefined as T
  }
  return JSON.parse(text) as T
}
