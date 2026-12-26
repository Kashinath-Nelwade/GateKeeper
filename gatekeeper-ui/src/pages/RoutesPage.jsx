import { useState } from "react";
import { useApp } from "../AppContext";
import useApiData from "../hooks/useApiData";
import PageHeading from "../components/PageHeading";
import EmptyState from "../components/EmptyState";
import RouteDialog from "../dialogs/RouteDialog";
import VersionHistoryDialog from "../dialogs/VersionHistoryDialog";

export default function RoutesPage() {
  const { api, toast } = useApp();
  const { data, reload } = useApiData("/api/tenant/routes");
  const { data: organization } = useApiData("/api/tenant/organization");
  const [search, setSearch] = useState("");
  const [editing, setEditing] = useState(null); // {} = new route
  const [historyOf, setHistoryOf] = useState(null);
  const query = search.trim().toLowerCase();
  const rows = (data || []).filter((r) => [r.routeId, r.name, r.pathPattern].some((v) => v.toLowerCase().includes(query)));

  async function toggle(route) {
    try {
      await api(`/api/tenant/routes/${route.id}/status`, { method: "PATCH", body: { active: !route.active } });
      await reload();
      toast(route.active ? "Route deactivated" : "Route activated", `${route.routeId} received a new configuration version.`);
    } catch (e) {
      toast("Could not change route status", e.message, true);
    }
  }

  async function remove(route) {
    if (!window.confirm(`Delete route ${route.routeId}? Its configuration history will remain available.`)) return;
    try {
      await api(`/api/tenant/routes/${route.id}`, { method: "DELETE" });
      await reload();
      toast("Route deleted", `${route.routeId} was removed; its version history was retained.`);
    } catch (e) {
      toast("Could not delete route", e.message, true);
    }
  }

  const policyTags = (r) => {
    const tags = [
      r.requestsPerMinute && `${r.requestsPerMinute}/min`,
      r.idempotencyEnabled && "Idempotent",
      r.headerRules.length > 0 && `${r.headerRules.length} headers`,
    ].filter(Boolean);
    return tags.length ? tags : ["Base routing"];
  };

  return (
    <>
      <PageHeading eyebrow="GATEWAY CONFIGURATION" title="Routes" text="Routing, traffic controls and transformations for your organization.">
        <button className="button button-primary" type="button" onClick={() => setEditing({})}>+ New route</button>
      </PageHeading>
      <div className="table-card">
        <div className="table-toolbar">
          <label className="search-field">
            <span aria-hidden="true">⌕</span>
            <input placeholder="Search route ID, name or path" value={search} onChange={(e) => setSearch(e.target.value)} />
          </label>
          <button className="button button-quiet" type="button" onClick={reload}>Refresh</button>
        </div>
        {rows.length > 0 && (
          <div className="table-scroll">
            <table>
              <thead><tr><th>Route</th><th>Public path</th><th>Policies</th><th>Status</th><th>Version</th><th className="align-right">Actions</th></tr></thead>
              <tbody>
                {rows.map((r) => (
                  <tr key={r.id}>
                    <td><div className="cell-primary"><strong>{r.name}</strong><small>{r.routeId} · {r.allowedMethods.join(", ")}</small></div></td>
                    <td><span className="path-code" title={r.pathPattern}>{r.pathPattern}</span></td>
                    <td><div className="policy-tags">{policyTags(r).map((t) => <span className="policy-tag" key={t}>{t}</span>)}</div></td>
                    <td><span className={`status ${r.active ? "status-active" : "status-inactive"}`}>{r.active ? "ACTIVE" : "INACTIVE"}</span></td>
                    <td className="cell-secondary">v{r.configurationVersion}</td>
                    <td className="align-right">
                      <div className="row-actions">
                        <button className="row-action" onClick={() => setHistoryOf(r)}>Versions</button>
                        <button className="row-action" onClick={() => toggle(r)}>{r.active ? "Deactivate" : "Activate"}</button>
                        <button className="row-action" onClick={() => setEditing(r)}>Edit</button>
                        <button className="row-action danger" onClick={() => remove(r)}>Delete</button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {data && rows.length === 0 && <EmptyState title="No routes configured" text="Create the first route for this tenant." />}
      </div>
      {editing && <RouteDialog route={editing} slug={organization?.slug} onClose={() => setEditing(null)} onSaved={reload} />}
      {historyOf && <VersionHistoryDialog route={historyOf} onClose={() => setHistoryOf(null)} />}
    </>
  );
}
