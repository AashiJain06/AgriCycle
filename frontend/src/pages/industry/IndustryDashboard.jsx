import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errMsg } from '../../api';
import StatCard from '../../components/StatCard.jsx';
import { inr, num } from '../../utils';

export default function IndustryDashboard() {
  const [d, setD] = useState(null);
  const [rec, setRec] = useState([]);
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get('/dashboard').then((r) => setD(r.data)).catch((e) => setErr(errMsg(e)));
    api.get('/listings', { params: { recommended: true, sort: 'distance' } }).then((r) => setRec(r.data.slice(0, 4))).catch(() => {});
  }, []);

  return (
    <>
      <h2>Dashboard</h2>
      {err && <div className="error">{err}</div>}
      {d && (
        <div className="grid cols-4">
          <StatCard label="Total spent" value={inr(d.totalSpent)} />
          <StatCard label="Waste bought (kg)" value={num(d.kgBought, 0)} />
          <StatCard label="CO₂ avoided (kg, est.)" value={num(d.co2SavedKg, 0)} />
          <StatCard label="Open requests" value={d.openRequests} />
          <StatCard label="Pickups to complete" value={d.dealsInProgress} />
          <StatCard label="Completed deals" value={d.completedDeals} />
        </div>
      )}
      <div className="card" style={{ marginTop: 16 }}>
        <div className="actions" style={{ justifyContent: 'space-between', marginTop: 0 }}>
          <h3 style={{ margin: 0 }}>⭐ Recommended for you (matches the waste types you need, nearest first)</h3>
          <Link to="/industry/search" className="btn small">Search all waste</Link>
        </div>
        {rec.length === 0 && <p className="muted">No matching listings right now. Update the waste types you need in your Profile, or search all waste.</p>}
        <div className="grid cols-2" style={{ marginTop: 12 }}>
          {rec.map((l) => (
            <Link key={l.id} to={`/industry/listing/${l.id}`} className="card" style={{ color: 'inherit' }}>
              <b>{l.title}</b>
              <div className="muted">{l.wasteLabel} · {num(l.quantityKg, 0)} kg · {inr(l.pricePerKg)}/kg</div>
              <div className="muted">{[l.city, l.state].filter(Boolean).join(', ')}{l.distanceKm != null && ` · ${l.distanceKm} km away`}</div>
            </Link>
          ))}
        </div>
      </div>
    </>
  );
}
