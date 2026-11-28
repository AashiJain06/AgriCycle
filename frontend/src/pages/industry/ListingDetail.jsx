import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import api, { errMsg } from '../../api';
import LocationPicker from '../../components/LocationPicker.jsx';
import Badge from '../../components/Badge.jsx';
import { inr, num } from '../../utils';

export default function ListingDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [l, setL] = useState(null);
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const [f, setF] = useState({ quantityKg: '', offeredPricePerKg: '', message: '' });

  useEffect(() => {
    api.get(`/listings/${id}`).then((r) => {
      setL(r.data);
      setF((p) => ({ ...p, quantityKg: r.data.quantityKg, offeredPricePerKg: r.data.pricePerKg }));
    }).catch((e) => setErr(errMsg(e)));
  }, [id]);

  if (!l) return <div className="card">{err || 'Loading...'}</div>;

  const qty = Number(f.quantityKg) || 0;
  const total = qty * (Number(f.offeredPricePerKg) || 0);
  // transport cost scales with the quantity being requested
  const transport = l.distanceKm != null ? Math.max(300, l.distanceKm * (qty / 1000) * 3.5) : null;

  const send = async (e) => {
    e.preventDefault();
    setErr('');
    setBusy(true);
    try {
      await api.post('/requests', { listingId: l.id, quantityKg: qty, offeredPricePerKg: Number(f.offeredPricePerKg), message: f.message });
      navigate('/industry/requests');
    } catch (ex) {
      setErr(errMsg(ex));
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="grid cols-2">
      <div className="card">
        <span className="badge verified">{l.wasteLabel}</span> <Badge status={l.status} />
        <h2 style={{ marginTop: 8 }}>{l.title}</h2>
        {l.imageUrl && <img src={l.imageUrl} alt="" style={{ width: '100%', maxHeight: 220, objectFit: 'cover', borderRadius: 8 }} />}
        <p>{l.description || <span className="muted">No description</span>}</p>
        <p><b>{num(l.quantityKg, 0)} kg</b> available at <b>{inr(l.pricePerKg)}/kg</b></p>
        <p className="muted">
          👤 {l.farmerName} {l.farmerVerified && <span className="badge verified">verified</span>}
          {l.farmerRating != null && ` · ★ ${l.farmerRating}`}
        </p>
        <p className="muted">📍 {[l.city, l.state].filter(Boolean).join(', ')}</p>
        <div className="hint">🌱 Buying all of it avoids about <b>{num(l.co2Potential, 0)} kg</b> CO₂e (estimate).</div>
        {l.latitude != null && l.longitude != null && (
          <div style={{ marginTop: 12 }}><LocationPicker lat={l.latitude} lng={l.longitude} readOnly height={220} /></div>
        )}
      </div>

      <div className="card">
        <h3>Send purchase request</h3>
        {l.status !== 'AVAILABLE' ? <p className="muted">This listing is no longer available.</p> : (
          <form onSubmit={send}>
            <div className="row">
              <div className="field"><label>Quantity (kg, max {num(l.quantityKg, 0)})</label><input type="number" min="1" max={l.quantityKg} step="any" value={f.quantityKg} onChange={(e) => setF({ ...f, quantityKg: e.target.value })} required /></div>
              <div className="field"><label>Your offer (₹/kg)</label><input type="number" min="0.1" step="any" value={f.offeredPricePerKg} onChange={(e) => setF({ ...f, offeredPricePerKg: e.target.value })} required /></div>
            </div>
            <div className="field"><label>Message to farmer</label><textarea rows="3" value={f.message} onChange={(e) => setF({ ...f, message: e.target.value })} placeholder="Intended use, pickup timing..." /></div>
            <div className="hint">
              Material cost: <b>{inr(total)}</b>
              {transport != null && <> · Est. transport ({l.distanceKm} km): <b>{inr(transport)}</b> · Landed cost: <b>{inr(total + transport)}</b></>}
              {transport == null && <div className="muted">Set your plant location in Profile to see distance and transport cost.</div>}
            </div>
            {err && <div className="error">{err}</div>}
            <button className="btn" style={{ marginTop: 12 }} disabled={busy}>{busy ? 'Sending...' : 'Send request'}</button>
          </form>
        )}
      </div>
    </div>
  );
}
