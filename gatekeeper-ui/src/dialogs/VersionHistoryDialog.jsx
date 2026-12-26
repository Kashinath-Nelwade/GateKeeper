import useApiData from "../hooks/useApiData";
import Modal from "../components/Modal";
import EmptyState from "../components/EmptyState";
import { formatDateTime, prettyJson } from "../utils/format";

export default function VersionHistoryDialog({ route, onClose }) {
  const { data } = useApiData(`/api/tenant/route-versions/${encodeURIComponent(route.routeId)}`);

  return (
    <Modal wide eyebrow="CONFIGURATION HISTORY" title={`${route.routeId} versions`} onClose={onClose}>
      <div className="timeline">
        {!data && <EmptyState title="Loading" text="Loading route history..." />}
        {data?.length === 0 && <EmptyState title="No versions found" text="This route has no history yet." />}
        {data?.map((v) => (
          <article className="timeline-item" key={v.versionNumber}>
            <div>
              <h3>Version {v.versionNumber} · {v.changeType}</h3>
              <p>{formatDateTime(v.createdAt)}</p>
              <details><summary>View JSON snapshot</summary><pre>{prettyJson(v.configurationSnapshot)}</pre></details>
            </div>
            <span className="status status-active">v{v.versionNumber}</span>
          </article>
        ))}
      </div>
      <div className="modal-actions"><button className="button button-primary" type="button" onClick={onClose}>Done</button></div>
    </Modal>
  );
}
