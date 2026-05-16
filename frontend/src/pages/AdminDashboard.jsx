import { useEffect, useState } from 'react';
import { adminApi } from '../services/api.js';
import StatCard from '../components/StatCard.jsx';
import PageHeader from '../components/PageHeader.jsx';

export default function AdminDashboard() {
  const [overview, setOverview] = useState({});
  const [users, setUsers] = useState([]);

  useEffect(() => {
    adminApi.overview().then(setOverview).catch(() => setOverview({}));
    adminApi.users().then(setUsers).catch(() => setUsers([]));
  }, []);

  return (
    <div className="page-grid">
      <PageHeader
        title="Admin"
        subtitle="Monitor platform usage, user accounts, and overall interview performance."
      />
      <section className="stats">
        <StatCard label="Users" value={overview.totalUsers || 0} />
        <StatCard label="Created" value={overview.totalInterviews || 0} />
        <StatCard label="Attended" value={overview.attendedInterviews || 0} tone="green" />
        <StatCard label="Avg Score" value={`${overview.averageScore || 0}%`} tone="amber" />
      </section>
      <section className="panel wide">
        <h3>User Management</h3>
        <div className="table">
          <div className="row head"><span>Name</span><span>Email</span><span>Role</span><span>Attended</span></div>
          {users.map((user) => (
            <div className="row" key={user.id}><span>{user.name}</span><span>{user.email}</span><span>{user.role}</span><span>{user.attendedInterviews || 0}/{user.totalInterviews || 0}</span></div>
          ))}
        </div>
      </section>
      <section className="panel">
        <h3>Question Categories</h3>
        <div className="tags"><span>Technical</span><span>HR</span><span>Aptitude</span><span>Coding</span></div>
      </section>
      <section className="panel">
        <h3>Reports</h3>
        <p>Monitor placement readiness, weak skill clusters, interview attempts, and generated evaluations.</p>
      </section>
    </div>
  );
}
