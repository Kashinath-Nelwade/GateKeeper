import { useState } from "react";
import { useApp } from "../AppContext";
import useApiData from "../hooks/useApiData";
import PageHeading from "../components/PageHeading";
import EmptyState from "../components/EmptyState";
import OrganizationDialog from "../dialogs/OrganizationDialog";
import TenantAdminDialog from "../dialogs/TenantAdminDialog";
import { formatDate } from "../utils/format";

const BASE = "/api/platform/organizations";

export default function OrganizationsPage() {
  const { api, toast } = useApp();
  const { data, reload, setData } = useApiData(BASE);
  const [search, setSearch] = useState("");
  const [editing, setEditing] = useState(null); // {} = new organization
  const [adminFor, setAdminFor] = useState(null);
  const query = search.trim().toLowerCase();
  const rows = (data || []).filter((o) => o.name.toLowerCase().includes(query) || o.slug.toLowerCase().includes(query));

  async function changeStatus(organization, status) {
    try {
      await api(`${BASE}/${organization.id}/status`, { method: "PATCH", body: { status } });
      setData((list) => list.map((o) => (o.id === organization.id ? { ...o, status } : o)));
      toast("Status updated", `${organization.name} is now ${status.toLowerCase()}.`);
    } catch (e) {
      toast("Could not update status", e.message, true);
    }
  }

  async function remove(organization) {
    if (!window.confirm(`Soft-delete ${organization.name}? Its tenant administrator will no longer be able to log in.`)) return;
    try {
      await api(`${BASE}/${organization.id}`, { method: "DELETE" });
      await reload();
      toast("Organization deleted", `${organization.name} was soft-deleted.`);
    } catch (e) {
      toast("Could not delete organization", e.message, true);
    }
  }

  return (
    <>
      <PageHeading eyebrow="TENANT DIRECTORY" title="Organizations" text="Provision tenants, control status and manage their administrator.">
        <button className="button button-primary" type="button" onClick={() => setEditing({})}>+ New organization</button>
      </PageHeading>
      <div className="table-card">
        <div className="table-toolbar">
          <label className="search-field">
            <span aria-hidden="true">⌕</span>
            <input placeholder="Search name or slug" value={search} onChange={(e) => setSearch(e.target.value)} />
          </label>
          <button className="button button-quiet" type="button" onClick={reload}>Refresh</button>
        </div>
        {rows.length > 0 && (
          <div className="table-scroll">
            <table>
              <thead><tr><th>Organization</th><th>Slug</th><th>Status</th><th>Created</th><th className="align-right">Actions</th></tr></thead>
              <tbody>
                {rows.map((o) => (
                  <tr key={o.id}>
                    <td><div className="cell-primary"><strong>{o.name}</strong><small>ID {o.id}</small></div></td>
                    <td><span className="path-code">/{o.slug}</span></td>
                    <td>
                      <select className="status-select" aria-label={`Status for ${o.name}`} value={o.status}
                        onChange={(e) => changeStatus(o, e.target.value)}>
                        {["PENDING", "ACTIVE", "SUSPENDED"].map((s) => <option key={s}>{s}</option>)}
                      </select>
                    </td>
                    <td className="cell-secondary">{formatDate(o.createdAt)}</td>
                    <td className="align-right">
                      <div className="row-actions">
                        <button className="row-action" onClick={() => setAdminFor(o)}>Admin</button>
                        <button className="row-action" onClick={() => setEditing(o)}>Edit</button>
                        <button className="row-action danger" onClick={() => remove(o)}>Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {data && rows.length === 0 && <EmptyState title="No organizations yet" text="Create FoodFast or QuickShop to begin." />}
      </div>
      {editing && <OrganizationDialog organization={editing} onClose={() => setEditing(null)} onSaved={reload} />}
      {adminFor && <TenantAdminDialog organization={adminFor} onClose={() => setAdminFor(null)} />}
    </>
  );
}
