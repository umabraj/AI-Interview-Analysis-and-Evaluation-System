import { useEffect, useState } from 'react';
import { useParams, useLocation, Link } from 'react-router-dom';
import { interviewApi } from '../services/api.js';
import StatCard from '../components/StatCard.jsx';
import { scoreTone } from '../utils/formatters.js';
import PageHeader from '../components/PageHeader.jsx';

export default function Result() {
  const { id } = useParams();
  const location = useLocation();
  const [result, setResult] = useState(null);

  useEffect(() => {
    if (location.state?.result) {
      setResult(location.state.result);
      return;
    }
    if (id === 'offline' && location.state) {
      const { answers, questions } = location.state;
      const scored = questions.map((q) => {
        const ans = answers[q.id] || '';
        const score = ans.trim().length > 20 ? 65 : ans.trim().length > 5 ? 40 : 0;
        return {
          ...q,
          answer: ans,
          score,
          feedback: score >= 65 ? 'Decent answer.' : score > 0 ? 'Too brief.' : 'No answer provided.',
          explanation: score === 0
            ? 'You did not attempt this question. Review the topic before your next round.'
            : score < 65
            ? 'Your answer was too short. Aim for at least 3-4 sentences covering the concept, how it works, and an example.'
            : 'Good attempt. Add a concrete project example to strengthen it.',
          correctAnswer: score < 70 ? `A complete answer should define the topic, explain the key steps, and include one practical example for: ${q.prompt}` : null,
          correctExplanation: score < 70 ? 'Use this structure: definition, working, and example. Keep the answer relevant to the question and include important keywords.' : null
        };
      });
      const avg = Math.round(scored.reduce((s, q) => s + q.score, 0) / scored.length);
      setResult({
        averageScore: avg, technicalScore: avg, communicationScore: avg, relevanceScore: avg,
        strongAreas: avg >= 60 ? 'Attempted most questions' : 'Willingness to try',
        weakAreas: avg < 60 ? 'Answer depth, completeness' : 'Add more examples',
        summaryFeedback: `Your offline score is ${avg}%. Connect to the backend for full AI evaluation.`,
        questions: scored
      });
      return;
    }
    interviewApi.result(id).then(setResult).catch(() => setResult(null));
  }, [id, location.state]);

  if (!result) return <section className="panel"><h3>Loading result...</h3></section>;

  const questions = result.questions || [];
  const weakQuestions = questions.filter((q) => (q.score ?? 0) < 70);

  return (
    <div className="page-grid">
      <PageHeader
        title="Result"
        subtitle="Review scores, strengths, weaknesses, and question-by-question corrections."
        actions={(
          <>
            <Link className="secondary" to="/interview">Retake</Link>
            <Link className="ghost" to="/analytics">Analytics</Link>
          </>
        )}
      />
      <section className="stats">
        <StatCard label="Overall" value={`${result.averageScore}%`} tone={scoreTone(result.averageScore)} />
        <StatCard label="Technical" value={`${result.technicalScore}%`} tone={scoreTone(result.technicalScore)} />
        <StatCard label="Communication" value={`${result.communicationScore}%`} tone={scoreTone(result.communicationScore)} />
        <StatCard label="Relevance" value={`${result.relevanceScore}%`} tone={scoreTone(result.relevanceScore)} />
      </section>

      <section className="panel wide">
        <h3>AI Evaluation Summary</h3>
        <p>{result.summaryFeedback}</p>
        <div className="split">
          <div><h4>Strong Areas</h4><p>{result.strongAreas}</p></div>
          <div><h4>Weak Areas</h4><p>{result.weakAreas}</p></div>
        </div>
      </section>

      {weakQuestions.length > 0 && (
        <section className="panel wide">
          <h3>Wrong or Weak Answers</h3>
          <div style={{ display: 'grid', gap: 14, marginTop: 8 }}>
            {weakQuestions.map((q) => (
              <div key={q.id} className="q-card" style={{ borderColor: 'var(--red)' }}>
                <div className="q-top">
                  <span className="q-meta">{q.type}</span>
                  <span className="q-score" style={{ color: 'var(--red)' }}>{q.score ?? 0}%</span>
                </div>
                <p className="q-prompt">{q.prompt}</p>
                {q.answer && q.answer.trim() ? (
                  <p className="q-answer"><strong>Your answer:</strong> {q.answer}</p>
                ) : (
                  <p className="q-answer" style={{ color: 'var(--red)' }}><strong>No answer provided</strong></p>
                )}
                <p className="q-feedback" style={{ color: 'var(--red)' }}>{q.feedback}</p>
                {q.explanation && <p className="q-explain">{q.explanation}</p>}
                <div className="q-correct">
                  <p className="q-correct-title">Correct answer</p>
                  <p style={{ fontWeight: 800 }}>{q.correctAnswer || 'Review the expected concepts and answer with a clear definition, explanation, and example.'}</p>
                  <p style={{ marginTop: 8, color: 'var(--muted)' }}>{q.correctExplanation || 'Mention the important keywords and connect the answer to a real project or simple example.'}</p>
                </div>
              </div>
            ))}
          </div>
        </section>
      )}

      {questions.length > 0 && (
        <section className="panel wide">
          <h3>Question-by-Question Feedback</h3>
          <div style={{ display: 'grid', gap: 14, marginTop: 8 }}>
            {questions.map((q, i) => {
              const score = q.score ?? 0;
              const tone = scoreTone(score);
              const borderColor = tone === 'green' ? 'var(--green)' : tone === 'amber' ? 'var(--amber)' : 'var(--red)';
              return (
                <div key={q.id} className="q-card" style={{ borderColor }}>
                  <div className="q-top">
                    <span className="q-meta">Q{i + 1} · {q.type}</span>
                    <span className="q-score" style={{ color: borderColor }}>{score}%</span>
                  </div>
                  <p className="q-prompt">{q.prompt}</p>
                  {q.answer && q.answer.trim() ? (
                    <p className="q-answer"><strong>Your answer:</strong> {q.answer}</p>
                  ) : (
                    <p className="q-answer" style={{ color: 'var(--red)' }}><strong>No answer provided</strong></p>
                  )}
                  <p className="q-feedback" style={{ color: borderColor }}>{q.feedback}</p>
                  {q.explanation && (
                    <p className="q-explain">{q.explanation}</p>
                  )}
                  {q.correctAnswer && (
                    <div className="q-correct">
                      <p className="q-correct-title">Correct answer</p>
                      <p style={{ fontWeight: 800 }}>{q.correctAnswer}</p>
                      {q.correctExplanation ? <p style={{ marginTop: 8, color: 'var(--muted)' }}>{q.correctExplanation}</p> : null}
                    </div>
                  )}
                </div>
              );
            })}
          </div>
        </section>
      )}
    </div>
  );
}
