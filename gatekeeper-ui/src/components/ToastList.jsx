export default function ToastList({ toasts }) {
  return (
    <div className="toast-container" aria-live="polite">
      {toasts.map((t) => (
        <div key={t.id} className={`toast${t.error ? " error" : ""}`}>
          <div><strong>{t.title}</strong><span>{t.message}</span></div>
        </div>
      ))}
    </div>
  );
}
