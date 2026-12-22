const BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '');

async function request(path, options = {}) {
  const controller = new AbortController();
  const timeout = setTimeout(() => controller.abort(), options.timeout || 65000);

  try {
    const response = await fetch(`${BASE_URL}${path}`, {
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {}),
      },
      signal: controller.signal,
      ...options,
    });

    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json') ? await response.json() : await response.text();

    if (!response.ok) {
      const msg =
        (typeof data === 'object' && (data.message || data.error)) ||
        `Request failed with status ${response.status}`;
      const err = new Error(msg);
      err.status = response.status;
      err.payload = data;
      throw err;
    }
    return data;
  } catch (err) {
    if (err.name === 'AbortError') {
      throw new Error('Request timed out. Please verify the ClassRescue backend is running.');
    }
    if (err instanceof TypeError && err.message.includes('fetch')) {
      throw new Error('Unable to reach the ClassRescue backend API. Ensure the Spring Boot server is running.');
    }
    throw err;
  } finally {
    clearTimeout(timeout);
  }
}

export const api = {
  getHealth: () => request('/api/health'),
  getTimetable: () => request('/api/timetable'),
  getSummary: () => request('/api/timetable/summary'),
  getResources: () => request('/api/resources'),
  validateTimetable: (sessions) =>
    request('/api/timetable/validate', {
      method: 'POST',
      body: JSON.stringify(sessions || []),
    }),
  undoTimetable: () => request('/api/timetable/undo', { method: 'POST' }),
  resetDemo: () => request('/api/timetable/reset', { method: 'POST' }),
  addSession: (payload) =>
    request('/api/timetable/sessions', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  addResource: (payload) =>
    request('/api/resources', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
  analyzeDisruption: (message) =>
    request('/api/disruptions/analyze', {
      method: 'POST',
      body: JSON.stringify({ message }),
    }),
  resolveDisruption: (message) =>
    request('/api/disruptions/resolve', {
      method: 'POST',
      body: JSON.stringify({ message }),
    }),
  getHistory: () => request('/api/disruptions/history'),
  getDisruptionById: (id) => request(`/api/disruptions/${id}`),
  clearHistory: () => request('/api/disruptions/history', { method: 'DELETE' }),
  generateNotices: (payload = {}) =>
    request('/api/notices/generate', {
      method: 'POST',
      body: JSON.stringify(payload),
    }),
};
