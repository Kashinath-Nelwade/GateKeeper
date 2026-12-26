import { useEffect, useState } from "react";
import { useApp } from "../AppContext";
import Modal from "../components/Modal";

export default function TenantAdminDialog({ organization, onClose }) {
  const { api, toast } = useApp();
  const [form, setForm] = useState({ username: "", password: "", enabled: true });
  const [exists, setExists] = useState(false);
  const [busy, setBusy] = useState(true);
  const url = `/api/platform/organizations/${organization.id}/tenant-admin`;
  const update = (key, value) => setForm((f) => ({ ...f, [key]: value }));

  useEffect(() => {
    let current = true;
    api(url, { allow404: true })
      .then((admin) => {
        if (!current) return;
        if (admin) {
          setExists(true);
          setForm({ username: admin.username, password: "", enabled: admin.enabled });
        }
        setBusy(false);
      })
      .catch((e) => {
        if (!current) return;
        toast("Could not load administrator", e.message, true);
        onClose();
      });
    return () => { current = false; };
  }, [url]); // load once per organization

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    try {
      await api(url, { method: exists ? "PUT" : "POST", body: { ...form, username: form.username.trim() } });
      toast(exists ? "Administrator updated" : "Administrator created", `${form.username.trim()} can use the tenant panel.`);
      onClose();
    } catch (e) {
      toast("Could not save administrator", e.message, true);
      setBusy(false);
    }
  }

  async function remove() {
    if (!window.confirm("Delete this tenant administrator? This cannot be undone.")) return;
    try {
      await api(url, { method: "DELETE" });
      toast("Administrator deleted", "The management account has been removed.");
      onClose();
    } catch (e) {
      toast("Could not delete administrator", e.message, true);
    }
  }

  return (
    <Modal eyebrow="TENANT ACCESS" title="Tenant administrator" subtitle={`${organization.name} · /${organization.slug}`} onClose={onClose}>
      <form onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="field form-span"><span>Username</span>
            <input maxLength={100} placeholder="foodfast-admin" required value={form.username} onChange={(e) => update("username", e.target.value)} />
          </label>
          <label className="field form-span"><span>Password</span>
            <input type="password" minLength={8} maxLength={100} required value={form.password}
              placeholder={exists ? "Enter a new password" : "Minimum 8 characters"} onChange={(e) => update("password", e.target.value)} />
          </label>
          <label className="switch-row form-span">
            <span><strong>Account enabled</strong><small>Disabled users cannot log in.</small></span>
            <input type="checkbox" checked={form.enabled} onChange={(e) => update("enabled", e.target.checked)} />
          </label>
        </div>
        <div className="modal-actions split-actions">
          {exists ? <button className="button button-danger" type="button" onClick={remove}>Delete administrator</button> : <span />}
          <span />
          <button className="button button-quiet" type="button" onClick={onClose}>Cancel</button>
          <button className="button button-primary" type="submit" disabled={busy}>Save administrator</button>
        </div>
      </form>
    </Modal>
  );
}
