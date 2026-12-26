import { useState } from "react";
import { useApp } from "../AppContext";
import useApiData from "../hooks/useApiData";
import PageHeading from "../components/PageHeading";
import { formatDate } from "../utils/format";

function RenameForm({ currentName, onSaved }) {
  const { api, toast } = useApp();
  const [name, setName] = useState(currentName);
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    try {
      await api("/api/tenant/organization", { method: "PUT", body: { name: name.trim() } });
      await onSaved();
      toast("Organization updated", `The display name is now ${name.trim()}.`);
    } catch (e) {
      toast("Could not update organization", e.message, true);
    }
    setBusy(false);
  }

  return (
    <form className="profile-card profile-edit" onSubmit={handleSubmit}>
      <div><h3>Update display name</h3><p>The URL slug and lifecycle status remain platform-controlled.</p></div>
      <label className="field"><span>Organization name</span>
        <input maxLength={150} required value={name} onChange={(e) => setName(e.target.value)} />
      </label>
      <button className="button" type="submit" disabled={busy}>{busy ? "Saving..." : "Save name"}</button>
    </form>
  );
}

export default function OrganizationProfilePage() {
  const { data: org, reload } = useApiData("/api/tenant/organization");
  const details = org && [
    ["ORGANIZATION ID", org.id], ["STATUS", org.status],
    ["CREATED", formatDate(org.createdAt)], ["LAST UPDATED", formatDate(org.updatedAt)],
  ];

  return (
    <>
      <PageHeading eyebrow="TENANT PROFILE" title="My organization" text="View tenant identity and update the display name." />
      {org && (
        <div className="profile-grid">
          <article className="profile-card">
            <p className="eyebrow">TENANT IDENTITY</p><h2>{org.name}</h2><p className="muted">/{org.slug}</p>
            <div className="profile-details">
              {details.map(([label, value]) => <div key={label}><span>{label}</span><strong>{value}</strong></div>)}
            </div>
          </article>
          <RenameForm currentName={org.name} onSaved={reload} />
        </div>
      )}
    </>
  );
}
