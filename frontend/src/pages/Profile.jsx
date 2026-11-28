import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { useAuth } from '../AuthContext.jsx';
import Badge from '../components/Badge.jsx';
import LocationPicker from '../components/LocationPicker.jsx';
import { STATES } from '../utils';

export default function Profile() {
  const { user, refresh } = useAuth();
  const [f, setF] = useState(null);
  const [types, setTypes] = useState([]);
  const [msg, setMsg] = useState('');
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get('/me').then((r) => setF({ ...r.data, interestedTypes: r.data.interestedTypes || '' })).catch((e) => setErr(errMsg(e)));
    api.get('/public/waste-types').then((r) => setTypes(r.data)).catch(() => {});
  }, []);

  if (!f) return <div className="card">{err || 'Loading...'}</div>;
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const chosen = f.interestedTypes.split(',').filter(Boolean);
  const toggle = (k) => {
    const next = chosen.includes(k) ? chosen.filter((x) => x !== k) : [...chosen, k];
    setF({ ...f, interestedTypes: next.join(',') });
  };

  const save = async (e) => {
    e.preventDefault();
    setMsg(''); setErr('');
    try {
      await api.put('/me', f);
      await refresh();
      setMsg('Profile updated');
    } catch (ex) {
      setErr(errMsg(ex));
    }
  };

  return (
    <div className="card" style={{ maxWidth: 640, margin: '0 auto' }}>
      <h2>My profile</h2>
      <p>
        <Badge status={user.role} /> {user.verified ? <span className="badge verified">verified</span> : <span className="badge PENDING">not verified</span>}
        <span className="muted"> &nbsp; {f.email}</span>
      </p>
      <form onSubmit={save}>
        <div className="row">
          <div className="field"><label>Name</label><input value={f.name || ''} onChange={set('name')} /></div>
          <div className="field"><label>Phone</label><input value={f.phone || ''} onChange={set('phone')} /></div>
        </div>
        {f.role === 'FARMER' && (
          <div className="field"><label>Land / crop details</label><input value={f.landDetails || ''} onChange={set('landDetails')} /></div>
        )}
        {f.role === 'INDUSTRY' && (
          <>
            <div className="row">
              <div className="field"><label>Company</label><input value={f.companyName || ''} onChange={set('companyName')} /></div>
              <div className="field"><label>GST</label><input value={f.gstNumber || ''} onChange={set('gstNumber')} /></div>
            </div>
            <div className="field">
              <label>Waste types you need</label>
              <div className="checks">
                {types.map((t) => (
                  <label key={t.key}><input type="checkbox" checked={chosen.includes(t.key)} onChange={() => toggle(t.key)} /> {t.label}</label>
                ))}
              </div>
            </div>
          </>
        )}
        <div className="row">
          <div className="field"><label>City</label><input value={f.city || ''} onChange={set('city')} /></div>
          <div className="field">
            <label>State</label>
            <select value={f.state || ''} onChange={set('state')}>
              <option value="">Select</option>
              {STATES.map((s) => <option key={s}>{s}</option>)}
            </select>
          </div>
        </div>
        {f.role !== 'ADMIN' && (
          <div className="field">
            <label>Location</label>
            <LocationPicker lat={f.latitude} lng={f.longitude} onChange={(a, b) => setF({ ...f, latitude: a, longitude: b })} />
          </div>
        )}
        {msg && <div className="success">{msg}</div>}
        {err && <div className="error">{err}</div>}
        <button className="btn">Save changes</button>
      </form>
    </div>
  );
}
