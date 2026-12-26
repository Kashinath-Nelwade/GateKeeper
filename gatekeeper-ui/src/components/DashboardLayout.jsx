import { useState } from "react";
import { useApp } from "../AppContext";
import { initials } from "../utils/format";
import Brand from "./Brand";
import OverviewPage from "../pages/OverviewPage";
import OrganizationsPage from "../pages/OrganizationsPage";
import RoutesPage from "../pages/RoutesPage";
import OrganizationProfilePage from "../pages/OrganizationProfilePage";
import AuditRecordsPage from "../pages/AuditRecordsPage";

const PAGES = {
  overview: ["Overview", OverviewPage],
  organizations: ["Organizations", OrganizationsPage],
  routes: ["Routes", RoutesPage],
  organizationProfile: ["My organization", OrganizationProfilePage],
  audit: ["Audit records", AuditRecordsPage],
};

export default function DashboardLayout() {
  const { session, logout } = useApp();
  const [page, setPage] = useState("overview");
  const [menuOpen, setMenuOpen] = useState(false);
  const isPlatform = session.role === "PLATFORM_ADMIN";
  const menu = isPlatform
    ? ["overview", "organizations"]
    : ["overview", "routes", "organizationProfile", "audit"];
  const [title, CurrentPage] = PAGES[page];
  const goTo = (id) => { setPage(id); setMenuOpen(false); };

  return (
    <div className="app-shell">
      <aside className={`sidebar${menuOpen ? " open" : ""}`}>
        <Brand href="#overview" />
        <nav className="navigation" aria-label="Main navigation">
          {menu.map((id) => (
            <button key={id} type="button" className={page === id ? "active" : ""} onClick={() => goTo(id)}>
              {PAGES[id][0]}
            </button>
          ))}
        </nav>
        <div className="sidebar-user">
          <div className="avatar">{initials(session.username)}</div>
          <div>
            <strong>{session.username}</strong>
            <span>{isPlatform ? "Platform admin" : "Tenant admin"}</span>
          </div>
          <button className="icon-button" type="button" title="Sign out" aria-label="Sign out" onClick={logout}>↗</button>
        </div>
      </aside>

      <div className="workspace">
        <header className="topbar">
          <button className="icon-button mobile-menu" type="button" aria-label="Open menu" onClick={() => setMenuOpen(!menuOpen)}>☰</button>
          <div>
            <p className="eyebrow">GATEKEEPER / {isPlatform ? "PLATFORM" : "TENANT"}</p>
            <h2>{title}</h2>
          </div>
          <div className="topbar-meta">
            <span className="live-indicator"><i /> API connected</span>
            <span className="role-badge">{session.role}</span>
          </div>
        </header>
        <div className="page-content">
          <section className="page-section" key={page}><CurrentPage goTo={goTo} /></section>
        </div>
      </div>
    </div>
  );
}
