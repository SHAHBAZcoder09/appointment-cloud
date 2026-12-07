export const API_BASE = (import.meta.env && import.meta.env.VITE_API_BASE) || 'http://localhost:7000'
const DEFAULT_BASE = API_BASE

/**
 * One request seam for every portal: base URL, bearer token, and the
 * Result{code,message,data} envelope in one place.
 */
export function createApi(getToken, baseUrl = DEFAULT_BASE) {
  return async function api(path, options = {}) {
    const res = await fetch(`${baseUrl}${path}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${getToken ? getToken() : ''}`,
        ...(options.headers || {})
      }
    })
    const data = await res.json().catch(() => ({}))
    if (!res.ok) throw new Error(data.message || `HTTP ${res.status}`)
    if (data.code && data.code !== 200) throw new Error(data.message || 'Request failed')
    return data.data
  }
}
