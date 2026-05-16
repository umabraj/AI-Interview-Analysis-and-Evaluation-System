import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../services/api.js';

export function Login() {
  return <AuthForm mode="login" />;
}

export function Register() {
  return <AuthForm mode="register" />;
}

function AuthForm({ mode }) {
  const navigate = useNavigate();
  const isRegister = mode === 'register';
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const update = (event) => {
    setForm((current) => ({ ...current, [event.target.name]: event.target.value }));
  };

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);

    try {
      const payload = isRegister
        ? form
        : { email: form.email, password: form.password };
      const response = isRegister
        ? await authApi.register(payload)
        : await authApi.login(payload);

      localStorage.setItem('token', response.token);
      localStorage.setItem('user', JSON.stringify(response));
      navigate('/dashboard');
    } catch (err) {
      const message = err.response?.data?.message || err.response?.data?.error;
      if (message) {
        setError(message);
      } else if (err.code === 'ECONNABORTED') {
        setError('The server took too long to respond. Please try again.');
      } else if (err.request) {
        setError('Cannot reach the backend server. Please make sure it is running on port 8080.');
      } else {
        setError('Authentication failed. Please check your details.');
      }
    } finally {
      setLoading(false);
    }
  };

  return (
    <main className="auth-page">
      <section className="auth-card">
        <h1>{isRegister ? 'Create account' : 'Login'}</h1>
        <p className="auth-intro">
          {isRegister
            ? 'Start your mock interview practice with a new profile.'
            : 'Continue to your interview preparation dashboard.'}
        </p>

        <form className="form" onSubmit={submit}>
          {isRegister && (
            <label>
              Name
              <input name="name" value={form.name} onChange={update} placeholder="Your name" required />
            </label>
          )}
          <label>
            Email
            <input name="email" type="email" value={form.email} onChange={update} placeholder="you@example.com" required />
          </label>
          <label>
            Password
            <input name="password" type="password" value={form.password} onChange={update} placeholder="Minimum 6 characters" required minLength={6} />
          </label>

          {error && <p className="error">{error}</p>}
          <button className="primary" type="submit" disabled={loading}>
            {loading ? 'Please wait...' : isRegister ? 'Create account' : 'Login'}
          </button>
        </form>

        <p className="auth-footer">
          {isRegister ? 'Already have an account? ' : 'New here? '}
          <Link to={isRegister ? '/login' : '/register'}>
            {isRegister ? 'Login' : 'Create account'}
          </Link>
        </p>
      </section>
    </main>
  );
}
