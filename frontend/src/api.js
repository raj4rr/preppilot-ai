const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api'

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  })
  const text = await response.text()
  let payload = null
  try { payload = text ? JSON.parse(text) : null } catch { payload = text }
  if (!response.ok) {
    throw new Error(payload?.message || `Request failed (${response.status})`)
  }
  return payload
}

export const api = {
  dashboard: (examType) => request(`/dashboard?examType=${examType}`),
  tutorials: (examType) => request(`/tutorials?examType=${examType}`),
  tutorial: (data) => request('/tutorials/generate', { method: 'POST', body: JSON.stringify(data) }),
  tests: (examType) => request(`/tests?examType=${examType}`),
  test: (id) => request(`/tests/${id}`),
  generateTest: (data) => request('/tests/generate', { method: 'POST', body: JSON.stringify(data) }),
  submitTest: (id, data) => request(`/tests/${id}/submit`, { method: 'POST', body: JSON.stringify(data) }),
  chat: (data) => request('/chat', { method: 'POST', body: JSON.stringify(data) }),
  evaluate: (data) => request('/evaluations', { method: 'POST', body: JSON.stringify(data) }),
  ingest: (data) => request('/resources/ingest', { method: 'POST', body: JSON.stringify(data) }),
  system: () => request('/system/config'),
}
