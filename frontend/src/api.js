export async function request(path, { token, body, signal } = {}) {
  const headers = { Accept: 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  const response = await fetch(`/api/v1${path}`, {
    method: body === undefined ? 'GET' : 'POST',
    headers,
    signal,
    body: body === undefined ? undefined : JSON.stringify(body),
  });

  const payload = response.headers.get('Content-Type')?.includes('application/json')
    ? await response.json()
    : null;

  if (!response.ok) {
    const fallback = {
      401: 'Please check your credentials or sign in again.',
      403: 'You do not have access to this resource.',
      404: 'This resource could not be found.',
    };
    const validationMessage = response.status === 400 && payload && !payload.message
      ? Object.entries(payload).map(([field, message]) => `${field}: ${message}`).join('. ')
      : null;
    const error = new Error(payload?.message || validationMessage ||
      fallback[response.status] || `Request failed (${response.status}).`);
    error.status = response.status;
    throw error;
  }

  return payload;
}
