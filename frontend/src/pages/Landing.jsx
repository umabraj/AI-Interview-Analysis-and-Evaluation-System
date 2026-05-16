import { Link } from 'react-router-dom';

export default function Landing() {
  return (
    <section className="landing">
      <div className="hero-content">
        <span className="eyebrow">Placement-ready interview training</span>
        <h1>AI-Powered Interview Preparation & Evaluation System</h1>
        <p>Generate role-based questions from your resume, answer mock interviews with voice input, and track skill-wise progress through analytics.</p>
        <div className="hero-actions">
          <Link className="primary" to="/register">Start Preparation</Link>
          <Link className="secondary" to="/login">Login</Link>
        </div>
      </div>
      <div className="hero-panel">
        <h3>Personalized practice for every student</h3>
        <p>Upload your resume to identify your own skills, generate role-based interview questions, and review feedback based on your answers.</p>
        <div className="hero-points">
          <span>Resume skill analysis</span>
          <span>Role-based mock interviews</span>
          <span>Answer feedback and progress tracking</span>
        </div>
      </div>
    </section>
  );
}
