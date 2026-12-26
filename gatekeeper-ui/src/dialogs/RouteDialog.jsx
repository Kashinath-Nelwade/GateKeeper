import { useState } from "react";
import { useApp } from "../AppContext";
import Modal from "../components/Modal";
import HeaderRulesEditor from "./HeaderRulesEditor";

export default function RouteDialog({ route, slug, onClose, onSaved }) {
  const { api, toast } = useApp();
  const { id } = route;
  const [busy, setBusy] = useState(false);
  const [form, setForm] = useState({
    routeId: route.routeId || "",
    name: route.name || "",
    pathPattern: route.pathPattern || (slug ? `/${slug}/` : "/"),
    targetBaseUrl: route.targetBaseUrl || "",
    targetPathPrefix: id ? route.targetPathPrefix || "" : "/",
    requestsPerMinute: route.requestsPerMinute || "",
    responseTimeoutMs: route.responseTimeoutMs ?? 3000,
    allowedMethods: route.allowedMethods?.join(", ") || "GET",
    idempotencyEnabled: route.idempotencyEnabled || false,
    active: route.active || false,
  });
  const [rules, setRules] = useState(() => (route.headerRules || []).map((r, key) => ({ ...r, key })));

  // Connects an input to one field of the form
  const bind = (key) => ({ value: form[key], onChange: (e) => setForm((f) => ({ ...f, [key]: e.target.value })) });
  const check = (key) => ({ checked: form[key], onChange: (e) => setForm((f) => ({ ...f, [key]: e.target.checked })) });

  async function handleSubmit(event) {
    event.preventDefault();
    const body = {
      routeId: form.routeId.trim(),
      name: form.name.trim(),
      pathPattern: form.pathPattern.trim(),
      targetBaseUrl: form.targetBaseUrl.trim(),
      targetPathPrefix: form.targetPathPrefix.trim(),
      requestsPerMinute: form.requestsPerMinute ? Number(form.requestsPerMinute) : null,
      responseTimeoutMs: Number(form.responseTimeoutMs),
      idempotencyEnabled: form.idempotencyEnabled,
      active: form.active,
      allowedMethods: form.allowedMethods.split(",").map((m) => m.trim().toUpperCase()).filter(Boolean),
      headerRules: rules.map((r) => ({
        direction: r.direction,
        action: r.action,
        headerName: r.headerName.trim(),
        headerValue: r.action === "REMOVE" ? null : (r.headerValue || "").trim(),
      })),
    };
    setBusy(true);
    try {
      await api(`/api/tenant/routes${id ? `/${id}` : ""}`, { method: id ? "PUT" : "POST", body });
      onClose();
      await onSaved();
      toast(id ? "Route updated" : "Route created", `${body.routeId} was saved as a new configuration version.`);
    } catch (e) {
      toast("Could not save route", e.message, true);
      setBusy(false);
    }
  }

  return (
    <Modal wide eyebrow="GATEWAY CONFIGURATION" title={id ? "Edit route" : "New route"} onClose={onClose}>
      <form onSubmit={handleSubmit}>
        <div className="form-section">
          <h3>Route identity</h3>
          <div className="form-grid">
            <label className="field"><span>Route ID</span><input maxLength={100} placeholder="orders" required disabled={Boolean(id)} {...bind("routeId")} /></label>
            <label className="field"><span>Display name</span><input maxLength={200} placeholder="FoodFast Orders" required {...bind("name")} /></label>
            <label className="field form-span"><span>Public path pattern</span><input maxLength={500} placeholder="/foodfast/orders/**" required {...bind("pathPattern")} /></label>
            <label className="field"><span>Target base URL</span><input type="url" maxLength={1000} placeholder="http://localhost:8093" required {...bind("targetBaseUrl")} /></label>
            <label className="field"><span>Target path prefix</span><input maxLength={500} placeholder="/orders" required {...bind("targetPathPrefix")} /></label>
          </div>
        </div>
        <div className="form-section">
          <h3>Policies</h3>
          <div className="form-grid form-grid-three">
            <label className="field"><span>Requests / minute</span><input type="number" min="1" placeholder="100" {...bind("requestsPerMinute")} /></label>
            <label className="field"><span>Timeout (ms)</span><input type="number" min="1" required {...bind("responseTimeoutMs")} /></label>
            <label className="field"><span>Allowed methods</span><input placeholder="GET, POST" required {...bind("allowedMethods")} /><small>Comma-separated.</small></label>
            <label className="switch-row"><span><strong>Idempotency</strong><small>Protect duplicate operations.</small></span><input type="checkbox" {...check("idempotencyEnabled")} /></label>
            <label className="switch-row"><span><strong>Active</strong><small>Expose after saving.</small></span><input type="checkbox" {...check("active")} /></label>
          </div>
        </div>
        <HeaderRulesEditor rules={rules} setRules={setRules} />
        <div className="modal-actions">
          <button className="button button-quiet" type="button" onClick={onClose}>Cancel</button>
          <button className="button button-primary" type="submit" disabled={busy}>{busy ? "Saving..." : "Save route"}</button>
        </div>
      </form>
    </Modal>
  );
}
