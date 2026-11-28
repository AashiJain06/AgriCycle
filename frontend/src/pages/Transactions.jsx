import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { useAuth } from '../AuthContext.jsx';
import Badge from '../components/Badge.jsx';
import StatCard from '../components/StatCard.jsx';
import { fmtDate, inr, num } from '../utils';

export default function Transactions() {
  const { user } = useAuth();
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get('/transactions').then((r) => setRows(r.data)).catch((e) => setErr(errMsg(e)));
  }, []);

  const total = rows.reduce((a, r) => a + r.totalAmount, 0);
  const kg = rows.reduce((a, r) => a + r.quantityKg, 0);
  const co2 = rows.reduce((a, r) => a + r.co2SavedKg, 0);
  const farmer = user.role === 'FARMER';

  return (
    <>
      <h2>Transaction history</h2>
      {err && <div className="error">{err}</div>}
      <div className="grid cols-3" style={{ marginBottom: 16 }}>
        <StatCard label={farmer ? 'Total earned' : 'Total spent'} value={inr(total)} />
        <StatCard label="Quantity (kg)" value={num(kg, 0)} />
        <StatCard label="CO₂ avoided (kg, est.)" value={num(co2, 0)} />
      </div>
      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Date</th><th>Waste</th><th>{farmer ? 'Industry' : 'Farmer'}</th><th>Qty (kg)</th><th>Rate</th><th>Total</th><th>CO₂ saved</th><th>Payment</th></tr>
          </thead>
          <tbody>
            {rows.map((r) => (
              <tr key={r.id}>
                <td>{fmtDate(r.createdAt)}</td>
                <td>{r.title}</td>
                <td>{farmer ? r.industryName : r.farmerName}</td>
                <td>{num(r.quantityKg, 0)}</td>
                <td>{inr(r.pricePerKg)}</td>
                <td><b>{inr(r.totalAmount)}</b></td>
                <td>{num(r.co2SavedKg, 0)} kg</td>
                <td>{r.paymentMethod} <Badge status={r.paymentStatus} /></td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="8" className="muted">No completed deals yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
