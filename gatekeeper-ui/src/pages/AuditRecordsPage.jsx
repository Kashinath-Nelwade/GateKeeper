import useApiData from "../hooks/useApiData";
import PageHeading from "../components/PageHeading";
import EmptyState from "../components/EmptyState";
import { formatDateTime } from "../utils/format";

export default function AuditRecordsPage() {
  const { data, reload } = useApiData("/api/tenant/audit-records");

  return (
    <>
      <PageHeading eyebrow="OPERATOR HISTORY" title="Audit records" text="A chronological record of control-plane changes.">
        <button className="button button-quiet" type="button" onClick={reload}>Refresh</button>
      </PageHeading>
      <div className="table-card">
        {data?.length > 0 && (
          <div className="table-scroll">
            <table>
              <thead><tr><th>Action</th><th>Resource</th><th>Actor</th><th>Result</th><th>Correlation ID</th><th>Time</th></tr></thead>
              <tbody>
                {data.map((a, index) => (
                  <tr key={a.id ?? index}>
                    <td><div className="cell-primary"><strong>{a.action}</strong><small>{a.durationMs} ms</small></div></td>
                    <td><div className="cell-primary"><strong>{a.resourceType}</strong><small>{a.resourceId}</small></div></td>
                    <td>{a.actor}</td>
                    <td><span className="status status-active">{a.result}</span></td>
                    <td className="cell-secondary">{a.correlationId || "—"}</td>
                    <td className="cell-secondary">{formatDateTime(a.createdAt)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
        {data?.length === 0 && <EmptyState title="No audit records" text="Changes made from this panel will appear here." />}
      </div>
    </>
  );
}
