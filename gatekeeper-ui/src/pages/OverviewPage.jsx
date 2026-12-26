import { useApp } from "../AppContext";
import useApiData from "../hooks/useApiData";
import PageHeading from "../components/PageHeading";
import EmptyState from "../components/EmptyState";

const Loading = () => <EmptyState title="Loading" text="Loading control-plane summary..." />;

function Summary({ eyebrow, title, text, stats, spotlight }) {
  return (
    <>
      <PageHeading eyebrow={eyebrow} title={title} text={text} />
      <div className="stats-grid">
        {stats.map(([label, value, detail]) => (
          <article className="stat-card" key={label}><span>{label}</span><strong>{value}</strong><small>{detail}</small></article>
        ))}
      </div>
      <div className="spotlight-card">
        <div>
          <p className="eyebrow" style={{ color: "var(--lime)" }}>{spotlight.eyebrow}</p>
          <h2>{spotlight.title}</h2><p>{spotlight.text}</p>
        </div>
        <button className="button" type="button" onClick={spotlight.onClick}>{spotlight.button}</button>
      </div>
    </>
  );
}

function PlatformOverview({ goTo }) {
  const { data } = useApiData("/api/platform/organizations");
  if (!data) return <Loading />;
  const count = (status) => data.filter((o) => o.status === status).length;
  const pending = count("PENDING");
  const suspended = count("SUSPENDED");
  return (
    <Summary eyebrow="PLATFORM OPERATIONS" title="Control plane overview"
      text="Tenant provisioning and platform-level access at a glance."
      stats={[
        ["Organizations", data.length, "TOTAL TENANTS"],
        ["Active", count("ACTIVE"), "READY TO CONFIGURE"],
        ["Awaiting action", pending + suspended, `${pending} PENDING · ${suspended} SUSPENDED`],
      ]}
      spotlight={{
        eyebrow: "NEXT PLATFORM ACTION", title: "Provision a tenant without crossing its boundary.",
        text: "Create an organization, assign exactly one tenant administrator, then activate it. The tenant receives its own JWT-scoped workspace.",
        button: "Manage organizations →", onClick: () => goTo("organizations"),
      }} />
  );
}

function TenantOverview({ goTo }) {
  const { data: routes } = useApiData("/api/tenant/routes");
  const { data: organization } = useApiData("/api/tenant/organization");
  const { data: audits } = useApiData("/api/tenant/audit-records");
  if (!routes || !organization || !audits) return <Loading />;
  const policies = routes.filter((r) => r.requestsPerMinute || r.idempotencyEnabled || r.headerRules.length).length;
  return (
    <Summary eyebrow="TENANT CONTROL PLANE" title={organization.name}
      text="Your organization's gateway configuration, isolated by the JWT tenant claim."
      stats={[
        ["Routes", routes.length, "TOTAL CONFIGURED"],
        ["Active", routes.filter((r) => r.active).length, "AVAILABLE TO GATEWAY"],
        ["Policy-enabled", policies, `${audits.length} AUDIT RECORDS`],
      ]}
      spotlight={{
        eyebrow: "GATEWAY CONFIGURATION", title: "Shape traffic before it reaches your services.",
        text: "Define paths, destinations, methods, rate limits, idempotency and header transformations. Every mutation receives a durable version.",
        button: "Manage routes →", onClick: () => goTo("routes"),
      }} />
  );
}

export default function OverviewPage(props) {
  const { session } = useApp();
  return session.role === "PLATFORM_ADMIN" ? <PlatformOverview {...props} /> : <TenantOverview {...props} />;
}
