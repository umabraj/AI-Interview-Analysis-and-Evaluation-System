import { Bar, Doughnut, Line } from 'react-chartjs-2';
import { BarElement, CategoryScale, Chart as ChartJS, ArcElement, LinearScale, LineElement, PointElement, Tooltip, Legend } from 'chart.js';

ChartJS.register(CategoryScale, LinearScale, BarElement, ArcElement, LineElement, PointElement, Tooltip, Legend);

const colors = ['#2563eb', '#10b981', '#f59e0b', '#ef4444'];

export function SkillBar({ data = {} }) {
  return (
    <div className="chart-shell">
      <Bar data={{ labels: Object.keys(data), datasets: [{ label: 'Score', data: Object.values(data), backgroundColor: colors, borderRadius: 8 }] }} options={{ responsive: true, maintainAspectRatio: false, scales: { y: { min: 0, max: 100 } } }} />
    </div>
  );
}

export function ProgressLine({ progress = [] }) {
  if (!progress.length) {
    return <div className="chart-empty">Submit an interview to show your score trend.</div>;
  }
  const chartProgress = progress.length === 1 ? [0, progress[0]] : progress;
  const labels = progress.length === 1 ? ['Start', 'Round 1'] : progress.map((_, i) => `Round ${i + 1}`);
  return (
    <div className="chart-shell">
      <Line
        data={{ labels, datasets: [{ label: 'Average score', data: chartProgress, borderColor: '#2563eb', backgroundColor: '#93c5fd', pointBackgroundColor: '#2563eb', pointRadius: 5, tension: 0.35 }] }}
        options={{ responsive: true, maintainAspectRatio: false, scales: { y: { min: 0, max: 100 } } }}
      />
    </div>
  );
}

export function StrengthPie({ strong = [], weak = [] }) {
  return (
    <div className="chart-shell compact">
      <Doughnut data={{ labels: ['Strong Areas', 'Weak Areas'], datasets: [{ data: [Math.max(strong.length, 1), Math.max(weak.length, 1)], backgroundColor: ['#10b981', '#ef4444'] }] }} options={{ responsive: true, maintainAspectRatio: false }} />
    </div>
  );
}
