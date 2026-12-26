export default function HeaderRulesEditor({ rules, setRules }) {
  const add = () => setRules((list) => [...list, { key: Date.now(), direction: "REQUEST", action: "ADD", headerName: "", headerValue: "" }]);
  const change = (key, field, value) => setRules((list) => list.map((r) => (r.key === key ? { ...r, [field]: value } : r)));

  return (
    <div className="form-section">
      <div className="inline-heading">
        <div><h3>Header rules</h3><p className="muted">Add or remove request and response headers.</p></div>
        <button className="button button-quiet" type="button" onClick={add}>+ Add rule</button>
      </div>
      <div className="rules-list">
        {rules.map((r) => (
          <div className="rule-row" key={r.key}>
            <select aria-label="Header direction" value={r.direction} onChange={(e) => change(r.key, "direction", e.target.value)}>
              <option value="REQUEST">Request</option><option value="RESPONSE">Response</option>
            </select>
            <select aria-label="Header action" value={r.action} onChange={(e) => change(r.key, "action", e.target.value)}>
              <option value="ADD">Add</option><option value="REMOVE">Remove</option>
            </select>
            <input placeholder="Header name" aria-label="Header name" maxLength={200} required value={r.headerName || ""} onChange={(e) => change(r.key, "headerName", e.target.value)} />
            <input placeholder="Header value" aria-label="Header value" maxLength={2000} value={r.headerValue || ""} onChange={(e) => change(r.key, "headerValue", e.target.value)} />
            <button className="icon-button" type="button" aria-label="Remove header rule"
              onClick={() => setRules((list) => list.filter((x) => x.key !== r.key))}>×</button>
          </div>
        ))}
      </div>
    </div>
  );
}
