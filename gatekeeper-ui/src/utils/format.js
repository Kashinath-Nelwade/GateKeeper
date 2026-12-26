const format = (value, options) =>
  value ? new Intl.DateTimeFormat(undefined, options).format(new Date(value)) : "—";
const day = { year: "numeric", month: "short", day: "numeric" };

export const formatDate = (value) => format(value, day);
export const formatDateTime = (value) => format(value, { ...day, hour: "2-digit", minute: "2-digit" });
export const initials = (value) =>
  (value || "GK").split(/[-_.\s]+/).map((p) => p.charAt(0)).join("").slice(0, 2).toUpperCase();
export function prettyJson(value) {
  try { return JSON.stringify(JSON.parse(value), null, 2); } catch { return value; }
}
