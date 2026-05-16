import { useEffect, useState } from 'react';
import { resumeApi } from '../services/api.js';
import { formatDate } from '../utils/formatters.js';
import PageHeader from '../components/PageHeader.jsx';

export default function ResumeUpload() {
  const [file, setFile] = useState(null);
  const [resumes, setResumes] = useState([]);
  const [status, setStatus] = useState('');

  const load = () => resumeApi.list().then(setResumes).catch(() => setResumes([]));
  useEffect(() => { load(); }, []);

  const upload = async () => {
    if (!file) return;
    setStatus('Extracting resume details...');
    try {
      await resumeApi.upload(file);
      setStatus('Resume parsed and skills stored.');
      setFile(null);
      load();
    } catch (err) {
      setStatus(err.response?.data?.message || 'Could not analyse this resume. Please upload a readable PDF.');
    }
  };

  return (
    <div className="page-grid">
      <PageHeader
        title="Resume"
        subtitle="Upload a PDF resume to extract skills and get an AI suggestion for the best job domain to target."
      />
      <section className="panel wide upload-panel">
        <h3>Resume Upload</h3>
        <p>Upload a PDF resume to extract skills, technologies, and education for role-based question generation.</p>
        <input type="file" accept="application/pdf" onChange={(e) => setFile(e.target.files?.[0])} />
        <button className="primary" onClick={upload}>Upload PDF Resume</button>
        {status && <p className={status.startsWith('Could not') ? 'error' : 'success'}>{status}</p>}
      </section>
      {resumes.map((resume) => (
        <section className="panel" key={resume.id}>
          <h3>{resume.fileName}</h3>
          <p style={{ color: 'var(--muted)', fontSize: 13 }}>Uploaded {formatDate(resume.uploadedAt)}</p>
          <p>{resume.education}</p>
          {resume.suggestedDomain && (
            <div style={{ margin: '12px 0', padding: 12, borderRadius: 'var(--radius)', background: 'var(--surface-2)', border: '1px solid rgba(37, 99, 235, 0.18)' }}>
              <p style={{ margin: 0, fontWeight: 900, color: 'var(--primary)', fontSize: 13 }}>Suggested domain</p>
              <p style={{ margin: '6px 0 0', fontWeight: 800 }}>{resume.suggestedDomain}</p>
              {resume.suggestedDomainReason && <p style={{ margin: '6px 0 0', color: 'var(--muted)', fontSize: 13 }}>{resume.suggestedDomainReason}</p>}
            </div>
          )}
          <div className="tags">
            {resume.skills.length > 0
              ? resume.skills.map((skill) => <span key={skill.id || skill.name}>{skill.name}</span>)
              : <span>No explicit skills detected</span>}
          </div>
        </section>
      ))}
    </div>
  );
}
