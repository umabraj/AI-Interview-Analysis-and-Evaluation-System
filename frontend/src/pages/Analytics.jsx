import { useEffect, useState } from 'react';
import { analyticsApi } from '../services/api.js';
import { ProgressLine, SkillBar, StrengthPie } from '../charts/PerformanceCharts.jsx';
import PageHeader from '../components/PageHeader.jsx';
import StatCard from '../components/StatCard.jsx';

export default function Analytics() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    analyticsApi.get()
      .then((analytics) => {
        setData(analytics);
        setError('');
      })
      .catch((err) => {
        setData(null);
        if (err.response?.status === 401 || err.response?.status === 403) {
          setError('Please login again to view your analytics.');
        } else if (err.request) {
          setError('Could not reach the backend server. Please check that port 8080 is running.');
        } else {
          setError('Could not load analytics. Please try again.');
        }
      });
  }, []);

  if (error) return <section className="panel"><h3>Analytics unavailable</h3><p className="error">{error}</p></section>;
  if (!data) return <section className="panel"><h3>Loading analytics...</h3></section>;

  const hasAttempts = data.attendedInterviews > 0;

  return (
    <div className="page-grid">
      <PageHeader
        title="Analytics"
        subtitle="View trends across mock interviews, skill performance, and personalized improvement recommendations."
      />
      <section className="stats">
        <StatCard label="Interviews Attended" value={data.attendedInterviews} tone="green" />
        <StatCard label="Interviews Created" value={data.totalInterviews} />
        <StatCard label="Pending" value={data.pendingInterviews} tone="amber" />
        <StatCard label="Average Score" value={`${data.averageScore}%`} tone={data.averageScore >= 70 ? 'green' : data.averageScore >= 40 ? 'amber' : 'red'} />
      </section>
      {!hasAttempts && (
        <section className="panel wide">
          <h3>No completed interviews yet</h3>
          <p>Submit a mock interview to generate score trends, skill performance, strengths, weaknesses, and recommendations.</p>
        </section>
      )}
      <section className="panel wide"><h3>Progress Charts</h3><ProgressLine progress={data.progress} /></section>
      <section className="panel"><h3>Skill Performance</h3><SkillBar data={data.skillPerformance} /></section>
      <section className="panel"><h3>Strong vs Weak</h3><StrengthPie strong={data.strongAreas} weak={data.weakAreas} /></section>
      <section className="panel wide">
        <h3>Personalized Recommendations</h3>
        <div className="recommendations">
          {data.recommendations.length > 0
            ? data.recommendations.map((item) => (
              <article key={item.id}><strong>{item.topic}</strong><span>{item.priority}</span><p>{item.message}</p></article>
            ))
            : <p>No recommendations yet. Complete an interview to receive personalized guidance.</p>}
        </div>
      </section>
    </div>
  );
}
