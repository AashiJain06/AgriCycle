import { useEffect, useState } from 'react';
import api, { errMsg } from '../../api';
import Badge from '../../components/Badge.jsx';
import { fmtDate, inr, num } from '../../utils';

export default function AdminTransactions() {
  const [tx, setTx] = useState([]);
  const [reqs, setReqs] = useState([]);
  const [err, setErr] = useState('');

  useEffect(() => {
    api.get('/admin/transactions').then((r) => setTx(r.data)).catch((e) => setErr(errMsg(e)));
    api.get('/admin/requests').then((r) => setReqs(r.data)).catch((e) => setErr(errMsg(e)));
  }, []);

  return (
    <>
      <h2>Requests & transactions monitor</h2>
      {err && <div className="error">{err}</div>}
      <h3>All purchase requests</h3>
      <div className="card table-wrap" style={{ marginBottom: 20 }}>
        <table>
          <thead><tr><th>Date</th><th>Listing</th><th>Farmer</th><th>Industry</th><th>Qty (kg)</th><th>Offer</th><th>Agreed</th><th>Status</th><th>Pickup</th></tr></thead>
          <tbody>
            {reqs.map((r) => (
              <tr key={r.id}>
                <td>{fmtDate(r.createdAt)}</td><td>{r.listingTitle}</td><td>{r.farmerName}</td><td>{r.industryName}</td>
                <td>{num(r.quantityKg, 0)}</td><td>{inr(r.offeredPricePerKg)}</td><td>{r.agreedPricePerKg != null ? inr(r.agreedPricePerKg) : '-'}</td>
                <td><Badge status={r.status} /></td>
                <td>{r.pickup ? `${fmtDate(r.pickup.scheduledDate)} (${r.pickup.status})` : '-'}</td>
              </tr>
            ))}
            {reqs.length === 0 && <tr><td colSpan="9" className="muted">No requests yet.</td></tr>}
          </tbody>
        </table>
      </div>
      <h3>Completed transactions</h3>
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Date</th><th>Waste</th><th>Farmer</th><th>Industry</th><th>Qty (kg)</th><th>Total</th><th>CO₂ saved</th><th>Payment</th></tr></thead>
          <tbody>
            {tx.map((t) => (
              <tr key={t.id}>
                <td>{fmtDate(t.createdAt)}</td><td>{t.title}</td><td>{t.farmerName}</td><td>{t.industryName}</td>
                <td>{num(t.quantityKg, 0)}</td><td><b>{inr(t.totalAmount)}</b></td><td>{num(t.co2SavedKg, 0)} kg</td>
                <td>{t.paymentMethod} <Badge status={t.paymentStatus} /></td>
              </tr>
            ))}
            {tx.length === 0 && <tr><td colSpan="8" className="muted">No completed transactions yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
