import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errMsg } from '../../api';
import { STATES, inr, num } from '../../utils';

export default function SearchWaste() {
  const [types, setTypes] = useState([]);
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState('');
  const [fl, setFl] = useState({ q: '', type: '', state: '', city: '', minQty: '', maxPrice: '', sort: 'newest', recommended: false });
  const set = (k) => (e) => setFl({ ...fl, [k]: e.target.type === 'checkbox' ? e.target.checked : e.target.value });

  useEffect(() => {
    api.get('/public/waste-types').then((r) => setTypes(r.data)).catch(() => {});
  }, []);

  useEffect(() => {
    const params = {};
    Object.entries(fl).forEach(([k, v]) => {
      if (v !== '' && v !== false) params[k] = v;
    });
    const id = setTimeout(() => {
      api.get('/listings', { params }).then((r) => { setRows(r.data); setErr(''); }).catch((e) => setErr(errMsg(e)));
    }, 250);
    return () => clearTimeout(id);
  }, [fl]);

  return (
    <>
      <h2>Search agricultural waste</h2>
      <div className="card">
        <div className="filters">
          <input placeholder="Search keyword" value={fl.q} onChange={set('q')} />
          <select value={fl.type} onChange={set('type')}>
            <option value="">All waste types</option>
            {types.map((t) => <option key={t.key} value={t.key}>{t.label}</option>)}
          </select>
          <select value={fl.state} onChange={set('state')}>
            <option value="">All states</option>
            {STATES.map((s) => <option key={s}>{s}</option>)}
          </select>
          <input placeholder="City contains..." value={fl.city} onChange={set('city')} />
          <input type="number" placeholder="Min quantity (kg)" value={fl.minQty} onChange={set('minQty')} />
          <input type="number" placeholder="Max price (₹/kg)" value={fl.maxPrice} onChange={set('maxPrice')} />
          <select value={fl.sort} onChange={set('sort')}>
            <option value="newest">Newest first</option>
            <option value="distance">Nearest first</option>
            <option value="price">Lowest price</option>
            <option value="quantity">Largest quantity</option>
          </select>
          <label style={{ display: 'flex', alignItems: 'center', gap: 6, margin: 0 }}>
            <input type="checkbox" style={{ width: 'auto' }} checked={fl.recommended} onChange={set('recommended')} /> Only my needed types
          </label>
        </div>
      </div>
      {err && <div className="error">{err}</div>}
      <p className="muted" style={{ marginTop: 12 }}>{rows.length} listing(s) found</p>
      <div className="grid cols-3">
        {rows.map((l) => (
          <Link key={l.id} to={`/industry/listing/${l.id}`} className="card" style={{ color: 'inherit' }}>
            {l.imageUrl && <img src={l.imageUrl} alt="" style={{ width: '100%', height: 130, objectFit: 'cover', borderRadius: 8, marginBottom: 8 }} />}
            <span className="badge verified">{l.wasteLabel}</span>
            <h3 style={{ margin: '8px 0 4px' }}>{l.title}</h3>
            <div><b>{num(l.quantityKg, 0)} kg</b> · <b>{inr(l.pricePerKg)}/kg</b></div>
            <div className="muted">📍 {[l.city, l.state].filter(Boolean).join(', ') || 'Location not set'}</div>
            {l.distanceKm != null && <div className="muted">🚚 {l.distanceKm} km · est. transport {inr(l.transportCost)}</div>}
            <div className="muted">👤 {l.farmerName}{l.farmerRating != null && ` · ★ ${l.farmerRating}`}</div>
          </Link>
        ))}
      </div>
    </>
  );
}
