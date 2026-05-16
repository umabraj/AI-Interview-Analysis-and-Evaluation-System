import { NavLink, Outlet } from 'react-router-dom';

const nav = [
  ['Dashboard', '/dashboard'],
  ['Resume', '/resume'],
  ['Mock Interview', '/interview'],
  ['Analytics', '/analytics'],
  ['Admin', '/admin']
];

export default function AppShell() {
  const user = JSON.parse(localStorage.getItem('user') || '{}');

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-mark">AI</span>
          <div>
            <strong>InterviewPrep</strong>
            <small>Placement OS</small>
          </div>
        </div>
        <nav>
          {nav.map(([label, to]) => (
            <NavLink key={to} to={to}>{label}</NavLink>
          ))}
        </nav>
      </aside>
      <main className="main">
        <header className="topbar">
          <div>
            <small>Welcome</small>
            <h2>{user.name || 'Student'}</h2>
          </div>
        </header>
        <Outlet />
      </main>
    </div>
  );
}
