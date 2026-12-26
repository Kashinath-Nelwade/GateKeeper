import { useState } from "react";
import { useApp } from "../AppContext";
import Brand from "./Brand";

const DEMO_USERS = [
  ["Platform", "platform-admin", "platform123"],
  ["FoodFast", "foodfast-admin", "foodfast123"],
  ["QuickShop", "quickshop-admin", "quickshop123"],
];
const STEPS = [["01", "Manage", "Control plane"], ["02", "Route", "Data plane"], ["03", "Observe", "Analytics"]];

export default function LoginPage() {
  const { login } = useApp();
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await login(username.trim(), password);
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  }

  return (
    <main className="login-shell">
      <section className="login-story">
        <Brand large />
        <div className="story-copy">
          <p className="eyebrow">API MANAGEMENT SERVICE</p>
          <h1>One control plane.<br />Every tenant in its lane.</h1>
          <p className="story-lead">Provision organizations, configure gateway routes and keep every tenant boundary explicit.</p>
          <div className="architecture-strip" aria-label="GateKeeper architecture">
            {STEPS.map(([number, name, plane], index) => (
              <div key={number} style={{ display: "contents" }}>
                {index > 0 && <i />}
                <div><span>{number}</span><strong>{name}</strong><small>{plane}</small></div>
              </div>
            ))}
          </div>
        </div>
        <p className="story-footer">GateKeeper · Spring Boot API Gateway</p>
      </section>

      <section className="login-panel">
        <form className="login-card" onSubmit={handleSubmit}>
          <div>
            <p className="eyebrow">CONTROL PLANE ACCESS</p><h2>Welcome back</h2>
            <p className="muted">Sign in with a management account.</p>
          </div>
          <label className="field">
            <span>Username</span>
            <input autoFocus autoComplete="username" placeholder="platform-admin" required
              value={username} onChange={(e) => setUsername(e.target.value)} />
          </label>
          <label className="field">
            <span>Password</span>
            <span className="password-wrap">
              <input type={showPassword ? "text" : "password"} autoComplete="current-password"
                placeholder="Enter password" required value={password} onChange={(e) => setPassword(e.target.value)} />
              <button className="text-button" type="button" onClick={() => setShowPassword(!showPassword)}>
                {showPassword ? "Hide" : "Show"}
              </button>
            </span>
          </label>
          {error && <p className="form-error">{error}</p>}
          <button className="button button-primary button-wide" type="submit" disabled={busy}>
            {busy ? "Signing in..." : <><span>Sign in</span><span aria-hidden="true">→</span></>}
          </button>
          <div className="demo-access">
            <span>Demo shortcuts</span>
            <div>
              {DEMO_USERS.map(([label, user, pass]) => (
                <button key={user} type="button" className="chip"
                  onClick={() => { setUsername(user); setPassword(pass); }}>{label}</button>
              ))}
            </div>
          </div>
        </form>
      </section>
    </main>
  );
}
