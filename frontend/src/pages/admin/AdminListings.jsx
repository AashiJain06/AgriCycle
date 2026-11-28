import { useEffect, useState } from 'react';
import api, { errMsg } from '../../api';
import Badge from '../../components/Badge.jsx';
import { fmtDate, inr, num } from '../../utils';

export default function AdminListings() {
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState('');
  const load = () => api.get('/admin/listings').then((r) => setRows(r.data)).catch((e) => setErr(errMsg(e)));
  useEffect(() => { load(); }, []);

  const close = async (id) => {
    if (!window.confirm('Close/remove this listing?')) return;
    try {
      await api.post(`/admin/listings/${id}/close`);
      load();
    } catch (e) {
      setErr(errMsg(e));
    }
  };

  return (
    <>
      <h2>Manage listings</h2>
      {err && <div className="error">{err}</div>}
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Listed</th><th>Farmer</th><th>Waste</th><th>Title</th><th>Qty left</th><th>Price/kg</th><th>Location</th><th>Status</th><th /></tr></thead>
          <tbody>
            {rows.map((l) => (
              <tr key={l.id}>
                <td>{fmtDate(l.createdAt)}</td><td>{l.farmerName}</td><td>{l.wasteLabel}</td><td>{l.title}</td>
                <td>{num(l.quantityKg, 0)}</td><td>{inr(l.pricePerKg)}</td>
                <td>{[l.city, l.state].filter(Boolean).join(', ')}</td>
                <td><Badge status={l.status} /></td>
                <td>{l.status === 'AVAILABLE' && <button className="btn danger small" onClick={() => close(l.id)}>Remove</button>}</td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="9" className="muted">No listings.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
