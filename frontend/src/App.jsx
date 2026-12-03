import { useCallback, useState } from 'react';
import { request } from './api.js';
import { AdminDashboard } from './AdminDashboard.jsx';
import { TeacherDashboard } from './TeacherDashboard.jsx';
import { ParentDashboard, StudentDashboard } from './Schoolwork.jsx';

const portals = {
  ADMIN: [AdminDashboard, 'Administration'],
  TEACHER: [TeacherDashboard, 'Teaching'],
  PARENT: [ParentDashboard, 'Family'],
  STUDENT: [StudentDashboard, 'Student'],
};

export function App() {
  const [session, setSession] = useState(null);
  const [notice, setNotice] = useState('');

  const api = useCallback(async (path, options) => {
    try {
      return await request(path, { ...options, token: session?.token });
    } catch (error) {
      if (error.status === 401) {
        setSession(current => current?.token === session?.token ? null : current);
        setNotice('Your session expired. Sign in to continue.');
      }
      throw error;
    }
  }, [session?.token]);

  async function signIn(credentials) {
    const user = await request('/auth/login', { body: credentials });
    setNotice('');
    setSession(user);
  }

  if (!session) return <Login signIn={signIn} notice={notice} />;
  const [Dashboard, title] = portals[session.role];

  return (
    <>
      <header className="topbar">
        <div className="shell topbar-inner">
          <strong>Private School e-Service</strong>
          <div className="account">
            <span>{session.firstName} {session.lastName}</span>
            <button className="secondary" onClick={() => { setNotice(''); setSession(null); }}>
              Sign out
            </button>
          </div>
        </div>
      </header>
      <main className="shell workspace">
        <h1>{title}</h1>
        <Dashboard api={api} />
      </main>
    </>
  );
}

function Login({ signIn, notice }) {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    const credentials = Object.fromEntries(new FormData(event.currentTarget));
    setBusy(true);
    setError('');
    try {
      await signIn(credentials);
    } catch (failure) {
      setError(failure.message);
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="sign-in">
      <section className="panel login-card">
        <h1>Private School e-Service</h1>
        <form onSubmit={submit}>
          <label>Email<input type="email" name="email" autoComplete="username" required /></label>
          <label>Password<input type="password" name="password" autoComplete="current-password" required /></label>
          <button disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
        </form>
        {notice && <p role="status">{notice}</p>}
        {error && <p role="alert" className="error">{error}</p>}
      </section>
    </main>
  );
}
