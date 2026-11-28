import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api';
import StatCard from '../components/StatCard.jsx';
import { useLang } from '../i18n.jsx';
import { inr, num } from '../utils';

export default function Landing() {
  const { t } = useLang();
  const [s, setS] = useState(null);
  useEffect(() => {
    api.get('/public/stats').then((r) => setS(r.data)).catch(() => {});
  }, []);

  return (
    <>
      <div className="hero">
        <h1>{t('Turn crop waste into income')}</h1>
        <p>
          AgriLoop connects farmers who have agricultural waste with industries that use it as raw material.
          Instead of burning crop residue, list it, get requests, and earn - while cutting air pollution and
          building a circular economy.
        </p>
        <div className="actions">
          <Link to="/register" className="btn amber">{t('Get Started')}</Link>
          <Link to="/login" className="btn secondary">{t('Login')}</Link>
        </div>
      </div>

      {s && (
        <div className="grid cols-4" style={{ marginBottom: 24 }}>
          <StatCard label="Waste exchanged" value={`${num(s.kgSold, 0)} kg`} />
          <StatCard label="CO₂ emissions avoided (est.)" value={`${num(s.co2SavedKg, 0)} kg`} />
          <StatCard label="Paid to farmers" value={inr(s.farmerEarnings)} />
          <StatCard label="Farmers / Industries" value={`${s.farmers} / ${s.industries}`} />
        </div>
      )}

      <div className="grid cols-2">
        <div className="card">
          <h2>How it works</h2>
          <div className="steps">
            <div className="step"><b>Farmer lists waste</b><div className="muted">Type, quantity, price (with smart price suggestion) and location on map.</div></div>
            <div className="step"><b>Industry finds & requests</b><div className="muted">Search by type/location, see distance and transport cost, send an offer.</div></div>
            <div className="step"><b>Negotiate & accept</b><div className="muted">Farmer accepts, rejects or counters the price.</div></div>
            <div className="step"><b>Pickup with OTP</b><div className="muted">Industry schedules pickup; a handover OTP confirms delivery and records the payment.</div></div>
          </div>
        </div>
        <div className="card">
          <h2>Example</h2>
          <p>
            A farmer has <b>500 kg of rice straw</b> after harvest. Instead of burning it, he lists it on AgriLoop.
            A biomass or biofuel company looking for rice straw finds the listing, sends a request, and arranges
            collection after the farmer accepts.
          </p>
          <div className="hint">🌱 Every deal shows the estimated CO₂ emissions avoided and builds the farmer's <b>Green Score</b>.</div>
        </div>
      </div>
    </>
  );
}
