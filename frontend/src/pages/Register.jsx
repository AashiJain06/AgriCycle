import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import api, { errMsg } from '../api';
import { homeFor, useAuth } from '../AuthContext.jsx';
import LocationPicker from '../components/LocationPicker.jsx';
import { STATES } from '../utils';

export default function Register() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [role, setRole] = useState('FARMER');
  const [types, setTypes] = useState([]);
  const [interests, setInterests] = useState([]);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const [f, setF] = useState({
    name: '', email: '', password: '', phone: '', city: '', state: '',
    latitude: null, longitude: null, landDetails: '', companyName: '', gstNumber: '',
  });
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  useEffect(() => {
    api.get('/public/waste-types').then((r) => setTypes(r.data)).catch(() => {});
  }, []);

  const toggle = (k) =>
    setInterests((cur) => (cur.includes(k) ? cur.filter((x) => x !== k) : [...cur, k]));

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    setBusy(true);
    try {
      const body = { ...f, role, interestedTypes: role === 'INDUSTRY' ? interests.join(',') : null };
      const { data } = await api.post('/auth/register', body);
      login(data.token, data.user);
      navigate(homeFor(data.user.role));
    } catch (ex) {
      setErr(errMsg(ex));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="auth-box card">
      <h2>Create account</h2>
      <div className="tabs">
        <button type="button" className={role === 'FARMER' ? 'on' : ''} onClick={() => setRole('FARMER')}>🧑‍🌾 I am a Farmer</button>
        <button type="button" className={role === 'INDUSTRY' ? 'on' : ''} onClick={() => setRole('INDUSTRY')}>🏭 I am an Industry</button>
      </div>
      <form onSubmit={submit}>
        <div className="row">
          <div className="field"><label>Full name</label><input value={f.name} onChange={set('name')} required /></div>
          <div className="field"><label>Phone</label><input value={f.phone} onChange={set('phone')} /></div>
        </div>
        <div className="row">
          <div className="field"><label>Email</label><input type="email" value={f.email} onChange={set('email')} required /></div>
          <div className="field"><label>Password (min 6)</label><input type="password" minLength={6} value={f.password} onChange={set('password')} required /></div>
        </div>
        {role === 'FARMER' ? (
          <div className="field"><label>Land / crop details</label><input value={f.landDetails} onChange={set('landDetails')} placeholder="e.g. 8 acres, paddy and wheat" /></div>
        ) : (
          <>
            <div className="row">
              <div className="field"><label>Company name</label><input value={f.companyName} onChange={set('companyName')} required /></div>
              <div className="field"><label>GST number</label><input value={f.gstNumber} onChange={set('gstNumber')} /></div>
            </div>
            <div className="field">
              <label>Waste types you need (we will notify you about new matches)</label>
              <div className="checks">
                {types.map((t) => (
                  <label key={t.key}>
                    <input type="checkbox" checked={interests.includes(t.key)} onChange={() => toggle(t.key)} /> {t.label}
                  </label>
                ))}
              </div>
            </div>
          </>
        )}
        <div className="row">
          <div className="field"><label>City / Village</label><input value={f.city} onChange={set('city')} /></div>
          <div className="field">
            <label>State</label>
            <select value={f.state} onChange={set('state')}>
              <option value="">Select state</option>
              {STATES.map((s) => <option key={s}>{s}</option>)}
            </select>
          </div>
        </div>
        <div className="field">
          <label>{role === 'FARMER' ? 'Farm location' : 'Plant / factory location'} (used for distance & transport cost)</label>
          <LocationPicker lat={f.latitude} lng={f.longitude} onChange={(a, b) => setF((p) => ({ ...p, latitude: a, longitude: b }))} />
        </div>
        {err && <div className="error">{err}</div>}
        <button className="btn" disabled={busy}>{busy ? 'Please wait...' : 'Register'}</button>
        <span className="muted"> &nbsp; Already registered? <Link to="/login">Login</Link></span>
      </form>
    </div>
  );
}
