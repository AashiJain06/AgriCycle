import { useEffect, useState } from 'react';
import { Bar, BarChart, CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import api, { errMsg } from '../../api';
import StatCard from '../../components/StatCard.jsx';
import { inr, num } from '../../utils';

const toRows = (obj, key) => Object.entries(obj || {}).map(([name, v]) => ({ name, [key]: v }));

export default function AdminAnalytics() {
  const [a, setA] = useState(null);
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get('/admin/analytics').then((r) => setA(r.data)).catch((e) => setErr(errMsg(e)));
  }, []);

  if (!a) return <div className="card">{err || 'Loading...'}</div>;

  return (
    <>
      <h2>Platform analytics</h2>
      <div className="grid cols-4">
        <StatCard label="Farmers" value={a.farmers} />
        <StatCard label="Industries" value={a.industries} />
        <StatCard label="Pending verifications" value={a.pendingVerifications} />
        <StatCard label="Active listings" value={a.activeListings} />
        <StatCard label="Total requests" value={a.totalRequests} />
        <StatCard label="Completed deals" value={a.completedDeals} />
        <StatCard label="Waste sold (kg)" value={num(a.totalKgSold, 0)} />
        <StatCard label="Trade value" value={inr(a.totalValue)} />
        <StatCard label="CO₂ avoided (kg, est.)" value={num(a.totalCo2SavedKg, 0)} />
      </div>
      <div className="grid cols-2" style={{ marginTop: 16 }}>
        <div className="card">
          <h3>Waste sold by type (kg)</h3>
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={toRows(a.byWasteType, 'kg')}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" tick={{ fontSize: 11 }} /><YAxis /><Tooltip /><Bar dataKey="kg" fill="#2e7d32" /></BarChart>
          </ResponsiveContainer>
        </div>
        <div className="card">
          <h3>Monthly trade value (₹)</h3>
          <ResponsiveContainer width="100%" height={250}>
            <LineChart data={toRows(a.monthlyValue, 'value')}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" /><YAxis /><Tooltip /><Line type="monotone" dataKey="value" stroke="#1565c0" strokeWidth={2} /></LineChart>
          </ResponsiveContainer>
        </div>
        <div className="card">
          <h3>Waste sold by farmer state (kg)</h3>
          <ResponsiveContainer width="100%" height={250}>
            <BarChart data={toRows(a.byState, 'kg')}><CartesianGrid strokeDasharray="3 3" /><XAxis dataKey="name" tick={{ fontSize: 11 }} /><YAxis /><Tooltip /><Bar dataKey="kg" fill="#f9a825" /></BarChart>
          </ResponsiveContainer>
        </div>
      </div>
    </>
  );
}
