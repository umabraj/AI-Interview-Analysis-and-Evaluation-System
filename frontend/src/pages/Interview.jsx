import { useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { interviewApi } from '../services/api.js';
import PageHeader from '../components/PageHeader.jsx';

export default function Interview() {
  const navigate = useNavigate();
  const [config, setConfig] = useState({ roleName: 'Java Developer', difficulty: 'FRESHER', count: 8 });
  const [interview, setInterview] = useState(null);
  const [index, setIndex] = useState(0);
  const [answers, setAnswers] = useState({});
  const [recording, setRecording] = useState(false);
  const [voiceError, setVoiceError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const recognitionRef = useRef(null);
  const current = interview?.questions?.[index];

  const start = async () => {
    try {
      const data = await interviewApi.generate(config);
      setInterview(data);
    } catch {
      const local = localInterview(config);
      local._offline = true;
      setInterview(local);
    }
    setIndex(0);
    setAnswers({});
  };

  const record = () => {
    setVoiceError('');
    const SR = window.SpeechRecognition || window.webkitSpeechRecognition;
    if (!SR) {
      setVoiceError('Voice input requires Chrome or Edge. Brave browser may block it — try Chrome.');
      return;
    }
    if (recording) {
      recognitionRef.current?.stop();
      setRecording(false);
      return;
    }
    // Check mic permission first
    navigator.mediaDevices?.getUserMedia({ audio: true })
      .then(() => startRecognition(SR))
      .catch(() => {
        setVoiceError('Microphone access denied. Click the 🔒 icon in the address bar and allow microphone, then try again.');
      });
  };

  const startRecognition = (SR) => {
    const recognition = new SR();
    recognitionRef.current = recognition;
    recognition.continuous = false;
    recognition.lang = 'en-US';
    recognition.interimResults = false;
    recognition.onstart = () => setRecording(true);
    recognition.onresult = (event) => {
      const text = event.results[0][0].transcript;
      setAnswers((prev) => ({
        ...prev,
        [current.id]: ((prev[current.id] || '') + ' ' + text).trim()
      }));
    };
    recognition.onerror = (e) => {
      if (e.error === 'not-allowed') {
        setVoiceError('Microphone blocked. Click the 🔒 in the address bar → allow microphone → refresh the page.');
      } else if (e.error === 'network') {
        setVoiceError('Network error. If using Brave, switch to Chrome for voice input.');
      } else {
        setVoiceError(`Voice error: ${e.error}. Try again.`);
      }
      setRecording(false);
    };
    recognition.onend = () => setRecording(false);
    recognition.start();
  };

  const submit = async () => {
    if (submitting) return;
    setSubmitting(true);
    try {
      const filledAnswers = {};
      interview.questions.forEach((q) => {
        filledAnswers[q.id] = answers[q.id] || '';
      });

      if (interview._offline) {
        navigate('/result/offline', { state: { answers: filledAnswers, questions: interview.questions } });
        return;
      }

      const result = await interviewApi.submit(interview.id, filledAnswers);
      navigate(`/result/${result.interviewId}`, { state: { result } });
    } catch (err) {
      setSubmitting(false);
      alert('Submission failed. Please try again.');
    }
  };

  const answeredCount = interview ? Object.values(answers).filter(a => a && a.trim()).length : 0;
  const totalCount = interview?.questions?.length || 0;

  return (
    <div className="page-grid">
      <PageHeader
        title="Mock Interview"
        subtitle="Generate role-based questions and answer them one by one. Submit to get AI feedback and analytics."
        actions={interview ? <button className="ghost" onClick={() => setInterview(null)}>New Interview</button> : null}
      />
      {!interview ? (
        <section className="panel wide setup">
          <h3>Create Mock Interview</h3>
          <div className="form-row">
            <select value={config.roleName} onChange={(e) => setConfig({ ...config, roleName: e.target.value })}>
              <option>Java Developer</option>
              <option>Full Stack Developer</option>
              <option>AIML Engineer</option>
              <option>Data Analyst</option>
            </select>
            <select value={config.difficulty} onChange={(e) => setConfig({ ...config, difficulty: e.target.value })}>
              <option value="FRESHER">Fresher</option>
              <option value="EASY">Easy</option>
              <option value="MEDIUM">Medium</option>
              <option value="HARD">Hard</option>
            </select>
            <button className="primary" onClick={start}>Generate Questions</button>
          </div>
        </section>
      ) : (
        <section className="panel wide interview-card">
          <div className="interview-head">
            <span>Question {index + 1} of {totalCount} &nbsp;·&nbsp; {answeredCount}/{totalCount} answered</span>
            <strong>{current.type}</strong>
          </div>
          <h2>{current.prompt}</h2>
          <textarea
            value={answers[current.id] || ''}
            onChange={(e) => setAnswers({ ...answers, [current.id]: e.target.value })}
            placeholder="Type your answer here, or use Voice to Text"
          />
          {voiceError && <p className="error" style={{ marginTop: 6 }}>{voiceError}</p>}
          <div className="actions" style={{ marginTop: 12 }}>
            <button
              className={recording ? 'primary' : 'secondary'}
              onClick={record}
              title="Click to start/stop voice input"
            >
              {recording ? '🎙 Listening... (click to stop)' : '🎤 Voice to Text'}
            </button>
            <button className="ghost" disabled={index === 0} onClick={() => setIndex(index - 1)}>Previous</button>
            {index < totalCount - 1 ? (
              <button className="primary" onClick={() => setIndex(index + 1)}>Next Question</button>
            ) : (
              <button
                className="primary"
                onClick={submit}
                disabled={submitting}
                style={{ minWidth: 160 }}
              >
                {submitting ? 'Submitting...' : 'Submit Interview'}
              </button>
            )}
          </div>
          <div className="question-dots">
            {interview.questions.map((q, i) => (
              <button
                key={q.id}
                onClick={() => setIndex(i)}
                className={`dot ${i === index ? 'active' : ''} ${answers[q.id]?.trim() ? 'answered' : ''}`}
              >
                {i + 1}
              </button>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}

function localInterview(config) {
  const fresherQ = [
    'Tell me about yourself and why you chose software development.',
    'What is object-oriented programming? Explain with a real-life example.',
    'What is the difference between a class and an object?',
    'Explain what a database is and give an example of a simple SQL SELECT query.',
    'What is HTML and how does it differ from CSS?',
    'What is a loop? Write a simple example in any language you know.',
    'What does version control mean and have you used Git?',
    'Where do you see yourself in 2 years and what skills are you currently building?'
  ];
  const easyQ = [
    'What is the difference between an abstract class and an interface in Java?',
    'Explain what REST means and list the HTTP methods with their use cases.',
    'What is a primary key and a foreign key in a relational database?',
    'What is the difference between == and .equals() in Java?',
    'Explain what Git branching is and why it is useful.',
    'What is dependency injection and why is it used in Spring?',
    'What is the difference between ArrayList and LinkedList?',
    'Explain what a try-catch-finally block does in Java.'
  ];
  const mediumQ = [
    'Explain the difference between HashMap and ConcurrentHashMap and when to use each.',
    'How does Spring Boot auto-configuration work internally?',
    'Write a SQL query to find the second highest salary from an employees table.',
    'Describe the SOLID principles and give a real example of the Open/Closed principle.',
    'How would you handle database transactions in a microservices architecture?',
    'Explain how JWT authentication works and what its security limitations are.',
    'What is the difference between optimistic and pessimistic locking in JPA?',
    'How would you design a REST API for a multi-tenant SaaS application?'
  ];
  const hardQ = [
    'Explain the internals of the JVM garbage collector and how G1GC differs from ZGC.',
    'Design a distributed rate limiter that works across multiple data centers.',
    'How would you implement a lock-free concurrent queue in Java?',
    'Describe the CAP theorem and how you would design a system prioritizing consistency.',
    'Walk through how you would debug a memory leak in a production Spring Boot application.',
    'Implement an LRU cache with O(1) get and put — explain your design choices.',
    'How does the Java memory model handle visibility and ordering guarantees across threads?',
    'Design a real-time leaderboard system that handles 1 million concurrent users.'
  ];

  const bankMap = { FRESHER: fresherQ, EASY: easyQ, MEDIUM: mediumQ, HARD: hardQ };
  const bank = bankMap[config.difficulty] || fresherQ;

  return {
    id: 1,
    roleName: config.roleName,
    difficulty: config.difficulty,
    questions: bank.slice(0, config.count).map((prompt, i) => ({
      id: i + 1,
      type: ['TECHNICAL', 'HR', 'APTITUDE', 'CODING'][i % 4],
      prompt
    }))
  };
}
