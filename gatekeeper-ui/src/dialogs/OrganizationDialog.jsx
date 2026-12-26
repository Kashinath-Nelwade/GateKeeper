import { useState } from "react";
import { useApp } from "../AppContext";
import Modal from "../components/Modal";

export default function OrganizationDialog({ organization, onClose, onSaved }) {
  const { api, toast } = useApp();
  const [name, setName] = useState(organization.name || "");
  const [slug, setSlug] = useState(organization.slug || "");
  const [busy, setBusy] = useState(false);
  const { id } = organization;

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    try {
      await api(`/api/platform/organizations${id ? `/${id}` : ""}`, {
        method: id ? "PUT" : "POST", body: { name: name.trim(), slug: slug.trim() },
      });
      onClose();
      await onSaved();
      toast(id ? "Organization updated" : "Organization created", `${name.trim()} has been saved.`);
    } catch (e) {
      toast("Could not save organization", e.message, true);
      setBusy(false);
    }
  }

  return (
    <Modal eyebrow="PLATFORM OPERATION" title={id ? "Edit organization" : "New organization"} onClose={onClose}>
      <form onSubmit={handleSubmit}>
        <div className="form-grid">
          <label className="field form-span"><span>Name</span>
            <input autoFocus maxLength={150} placeholder="FoodFast" required value={name} onChange={(e) => setName(e.target.value)} />
          </label>
          <label className="field form-span"><span>Slug</span>
            <input maxLength={100} pattern="[a-z0-9]+(?:-[a-z0-9]+)*" placeholder="foodfast" required value={slug} onChange={(e) => setSlug(e.target.value)} />
            <small>Lowercase letters, numbers and hyphens.</small>
          </label>
        </div>
        <div className="modal-actions">
          <button className="button button-quiet" type="button" onClick={onClose}>Cancel</button>
          <button className="button button-primary" type="submit" disabled={busy}>{busy ? "Saving..." : "Save organization"}</button>
        </div>
      </form>
    </Modal>
  );
}
