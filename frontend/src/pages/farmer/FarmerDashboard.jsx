import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errMsg } from '../../api';
import { useLang } from '../../i18n.jsx';
import StatCard from '../../components/StatCard.jsx';
import { inr, num } from '../../utils';

export default function FarmerDashboard() {
  const { t } = useLang();
  const [d, setD] = useState(null);
  const [types, setTypes] = useState([]);
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get('/dashboard').then((r) => setD(r.data)).catch((e) => setErr(errMsg(e)));
    api.get('/public/waste-types').then((r) => setTypes(r.data)).catch(() => {});
  }, []);

  const month = new Date().getMonth() + 1;
  const inSeason = types.filter((x) => x.peakMonths.includes(month));

  return (
    <>
      <h2>{t('Dashboard')}</h2>
      {err && <div className="error">{err}</div>}
      {d && (
        <div className="grid cols-4">
          <StatCard label={t('Total Earned')} value={inr(d.totalEarned)} />
          <StatCard label={t('Waste Sold (kg)')} value={num(d.kgSold, 0)} />
          <StatCard label={t('CO₂ Saved (kg)')} value={num(d.co2SavedKg, 0)} sub="estimated emissions avoided" />
          <StatCard label={t('Green Score')} value={`🌱 ${d.greenScore}`} sub={d.greenLevel} />
          <StatCard label={t('Active Listings')} value={d.activeListings} />
          <StatCard label={t('Pending Requests')} value={d.pendingRequests} />
          <StatCard label="Deals in progress" value={d.dealsInProgress} />
        </div>
      )}

      <div className="grid cols-2" style={{ marginTop: 16 }}>
        <div className="card">
          <h3>🗓 {t('In season now')}</h3>
          {inSeason.length === 0 && <p className="muted">No major harvest residue this month.</p>}
          {inSeason.map((x) => (
            <p key={x.key} style={{ margin: '6px 0' }}><b>{x.label}</b> <span className="muted">- {x.uses}</span></p>
          ))}
          <Link to="/farmer/new" className="btn" style={{ display: 'inline-block', marginTop: 8 }}>{t('List Waste')}</Link>
        </div>
        <div className="card">
          <h3>♻ What can your waste become?</h3>
          {types.slice(0, 5).map((x) => (
            <p key={x.key} style={{ margin: '6px 0' }}><b>{x.label}:</b> <span className="muted">{x.uses}</span></p>
          ))}
        </div>
      </div>
    </>
  );
}
