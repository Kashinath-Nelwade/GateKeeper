function correlationId() {
  return window.crypto?.randomUUID?.() ?? `ui-${Date.now()}-${Math.random().toString(16).slice(2)}`;
}

export async function apiRequest(path, { method = "GET", body, token, allow404, onUnauthorized } = {}) {
  const headers = { Accept: "application/json" };
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;
  if (method !== "GET") headers["X-Correlation-ID"] = correlationId();

  const response = await fetch(path, {
    method, headers, body: body === undefined ? undefined : JSON.stringify(body),
  });

  if (response.status === 401 && onUnauthorized) {
    onUnauthorized();
    throw new Error("Your session expired. Please sign in again.");
  }
  if (response.status === 404 && allow404) return null;

  const isJson = (response.headers.get("content-type") || "").includes("application/json");
  const data = isJson ? await response.json() : null;
  if (!response.ok) {
    let message = data?.message || `Request failed with status ${response.status}`;
    const details = Object.entries(data?.errors || {}).map(([k, v]) => `${k}: ${v}`).join(" · ");
    if (details) message += ` — ${details}`;
    throw new Error(message);
  }
  return data;
}
