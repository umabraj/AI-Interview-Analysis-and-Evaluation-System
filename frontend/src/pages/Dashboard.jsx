import { useEffect, useState } from 'react';
import StatCard from '../components/StatCard.jsx';
import { SkillBar, ProgressLine } from '../charts/PerformanceCharts.jsx';
import { analyticsApi, chatApi } from '../services/api.js';
import PageHeader from '../components/PageHeader.jsx';
import { scoreTone } from '../utils/formatters.js';

export default function Dashboard() {
  const [analytics, setAnalytics] = useState(null);
  const [chat, setChat] = useState('');
  const [reply, setReply] = useState('');

  useEffect(() => {
    analyticsApi.get().then(setAnalytics).catch(() => setAnalytics(fallback));
  }, []);

  const ask = async () => {
    if (!chat.trim()) return;
    const response = await chatApi.ask(chat).catch(() => ({ reply: 'Revise fundamentals, practice timed answers, and retake a mock round.' }));
    setReply(response.reply);
  };

  const data = analytics || fallback;
  return (
    <div className="page-grid">
      <PageHeader
        title="Dashboard"
        subtitle="Track progress, practice with the assistant, and review your skill-wise strengths and gaps."
      />
      <section className="stats">
        <StatCard label="Attended" value={data.attendedInterviews} tone="green" />
        <StatCard label="Created" value={data.totalInterviews} />
        <StatCard label="Average Score" value={`${data.averageScore}%`} tone={scoreTone(data.averageScore)} />
        <StatCard label="Weak Areas" value={data.weakAreas.length} tone="amber" />
      </section>
      <section className="panel wide">
        <h3>Skill-wise Performance</h3>
        <SkillBar data={data.skillPerformance} />
      </section>
      <section className="panel">
        <h3>Progress Trend</h3>
        <ProgressLine progress={data.progress} />
      </section>
      <section className="panel">
        <h3>AI Chatbot Assistant</h3>
        <textarea value={chat} onChange={(e) => setChat(e.target.value)} placeholder="Ask for a study plan or interview tip" />
        <button className="primary" onClick={ask}>Ask Assistant</button>
        {reply && <p className="assistant-reply">{reply}</p>}
      </section>
    </div>
  );
}

const fallback = {
  totalInterviews: 0,
  attendedInterviews: 0,
  pendingInterviews: 0,
  averageScore: 0,
  strongAreas: [],
  weakAreas: [],
  skillPerformance: { Technical: 0, Communication: 0, Relevance: 0, Aptitude: 0 },
  progress: [],
  recommendations: []
};
