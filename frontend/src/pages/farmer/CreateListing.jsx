import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api, { errMsg } from '../../api';
import { useAuth } from '../../AuthContext.jsx';
import LocationPicker from '../../components/LocationPicker.jsx';
import { STATES, inr } from '../../utils';

export default function CreateListing() {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [types, setTypes] = useState([]);
  const [sug, setSug] = useState(null);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const [f, setF] = useState({
    wasteType: 'RICE_STRAW', title: '', description: '', quantityKg: '', pricePerKg: '',
    city: user.city || '', state: user.state || '', latitude: user.latitude, longitude: user.longitude, imageUrl: '',
  });
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  useEffect(() => {
    api.get('/public/waste-types').then((r) => setTypes(r.data)).catch(() => {});
  }, []);

  const suggest = async () => {
    setErr('');
    try {
      const { data } = await api.get('/insights/price', { params: { type: f.wasteType, quantityKg: f.quantityKg || 0 } });
      setSug(data);
    } catch (e) {
      setErr(errMsg(e));
    }
  };

  const submit = async (e) => {
    e.preventDefault();
    setErr('');
    setBusy(true);
    try {
      await api.post('/listings', { ...f, quantityKg: Number(f.quantityKg), pricePerKg: Number(f.pricePerKg) });
      navigate('/farmer/listings');
    } catch (ex) {
      setErr(errMsg(ex));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="card" style={{ maxWidth: 760, margin: '0 auto' }}>
      <h2>List your agricultural waste</h2>
      <form onSubmit={submit}>
        <div className="row">
          <div className="field">
            <label>Waste type</label>
            <select value={f.wasteType} onChange={(e) => { setF({ ...f, wasteType: e.target.value }); setSug(null); }}>
              {types.map((t) => <option key={t.key} value={t.key}>{t.label}</option>)}
            </select>
          </div>
          <div className="field"><label>Title</label><input value={f.title} onChange={set('title')} placeholder="e.g. Basmati rice straw after harvest" required /></div>
        </div>
        <div className="field"><label>Description</label><textarea rows="2" value={f.description} onChange={set('description')} placeholder="Dry/wet, baled/loose, storage..." /></div>
        <div className="row">
          <div className="field"><label>Quantity (kg)</label><input type="number" min="1" step="any" value={f.quantityKg} onChange={set('quantityKg')} required /></div>
          <div className="field"><label>Price per kg (₹)</label><input type="number" min="0.1" step="any" value={f.pricePerKg} onChange={set('pricePerKg')} required /></div>
        </div>
        <button type="button" className="btn small secondary" onClick={suggest}>💡 Suggest a fair price</button>
        {sug && (
          <div className="hint">
            Suggested: <b>{inr(sug.suggestedPrice)}/kg</b> (range {inr(sug.minPrice)} - {inr(sug.maxPrice)}).
            <div className="muted">{sug.note}</div>
            <button type="button" className="btn small" style={{ marginTop: 6 }} onClick={() => setF({ ...f, pricePerKg: sug.suggestedPrice })}>Use this price</button>
          </div>
        )}
        <div className="row" style={{ marginTop: 12 }}>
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
          <label>Waste location</label>
          <LocationPicker lat={f.latitude} lng={f.longitude} onChange={(a, b) => setF((p) => ({ ...p, latitude: a, longitude: b }))} />
        </div>
        <div className="field"><label>Photo URL (optional)</label><input value={f.imageUrl} onChange={set('imageUrl')} placeholder="https://..." /></div>
        {err && <div className="error">{err}</div>}
        <button className="btn" disabled={busy}>{busy ? 'Saving...' : 'Publish listing'}</button>
      </form>
    </div>
  );
}
