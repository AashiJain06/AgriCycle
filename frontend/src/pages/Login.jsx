import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { errMsg } from '../api';
import { homeFor, useAuth } from '../AuthContext.jsx';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ email: '', password: '' });
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    setBusy(true);
    try {
      const { data } = await api.post('/auth/login', form);
      login(data.token, data.user);
      navigate(homeFor(data.user.role));
    } catch (ex) {
      setErr(errMsg(ex));
    } finally {
      setBusy(false);
    }
  };

  const fill = (email, password) => setForm({ email, password });

  return (
    <div className="auth-box card">
      <h2>Login</h2>
      <form onSubmit={submit}>
        <div className="field"><label>Email</label><input type="email" value={form.email} onChange={set('email')} required /></div>
        <div className="field"><label>Password</label><input type="password" value={form.password} onChange={set('password')} required /></div>
        {err && <div className="error">{err}</div>}
        <button className="btn" disabled={busy}>{busy ? 'Please wait...' : 'Login'}</button>
        <span className="muted"> &nbsp; New here? <Link to="/register">Create an account</Link></span>
      </form>
      <div className="hint">
        <b>Demo accounts</b> (click to fill):
        <div className="actions">
          <button type="button" className="btn small secondary" onClick={() => fill('farmer@demo.com', 'demo123')}>Farmer</button>
          <button type="button" className="btn small secondary" onClick={() => fill('industry@demo.com', 'demo123')}>Industry</button>
          <button type="button" className="btn small secondary" onClick={() => fill('admin@agriloop.com', 'admin123')}>Admin</button>
        </div>
      </div>
    </div>
  );
}
