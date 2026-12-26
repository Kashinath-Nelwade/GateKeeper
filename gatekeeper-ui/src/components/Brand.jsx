export default function Brand({ large, href = "/" }) {
  return (
    <a className={`brand${large ? " brand-large" : ""}`} href={href}>
      <span className="brand-mark" aria-hidden="true">GK</span><span>GateKeeper</span>
    </a>
  );
}
