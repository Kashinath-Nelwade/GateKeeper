import { useCallback, useMemo, useState } from "react";
import { AppContext } from "./AppContext";
import { apiRequest } from "./api/apiClient";
import LoginPage from "./components/LoginPage";
import DashboardLayout from "./components/DashboardLayout";
import ToastList from "./components/ToastList";

const SESSION_KEY = "gatekeeper-control-plane-session";

function readSession() {
  try {
    const saved = JSON.parse(sessionStorage.getItem(SESSION_KEY));
    return saved?.token && saved?.role ? saved : null;
  } catch {
    sessionStorage.removeItem(SESSION_KEY);
    return null;
  }
}

export default function App() {
  const [session, setSession] = useState(readSession);
  const [toasts, setToasts] = useState([]);

  const toast = useCallback((title, message, error = false) => {
    const id = `${Date.now()}-${Math.random()}`;
    setToasts((list) => [...list, { id, title, message, error }]);
    setTimeout(() => setToasts((list) => list.filter((t) => t.id !== id)), 4200);
  }, []);

  const clearSession = useCallback(() => {
    sessionStorage.removeItem(SESSION_KEY);
    setSession(null);
  }, []);

  const login = useCallback(async (username, password) => {
    const res = await apiRequest("/api/auth/login", { method: "POST", body: { username, password } });
    if (res.role !== "PLATFORM_ADMIN" && res.role !== "TENANT_ADMIN") {
      throw new Error("This panel supports platform and tenant administrators only.");
    }
    const next = { token: res.token, username, role: res.role, organizationId: res.organizationId };
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(next));
    setSession(next);
  }, []);

  const logout = useCallback(() => {
    clearSession();
    toast("Signed out", "Your browser session has been cleared.");
  }, [clearSession, toast]);

  const api = useCallback(
    (path, options) => apiRequest(path, { ...options, token: session?.token, onUnauthorized: clearSession }),
    [session, clearSession]
  );

  const value = useMemo(() => ({ session, login, logout, api, toast }), [session, login, logout, api, toast]);

  return (
    <AppContext.Provider value={value}>
      <ToastList toasts={toasts} />
      {session ? <DashboardLayout /> : <LoginPage />}
    </AppContext.Provider>
  );
}
