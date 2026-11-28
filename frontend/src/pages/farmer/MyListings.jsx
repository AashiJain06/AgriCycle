import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api, { errMsg } from '../../api';
import Badge from '../../components/Badge.jsx';
import { fmtDate, inr, num } from '../../utils';

export default function MyListings() {
  const [rows, setRows] = useState([]);
  const [err, setErr] = useState('');

  const load = () => api.get('/listings/mine').then((r) => setRows(r.data)).catch((e) => setErr(errMsg(e)));
  useEffect(() => { load(); }, []);

  const close = async (id) => {
    if (!window.confirm('Close this listing? Industries will no longer see it.')) return;
    try {
      await api.delete(`/listings/${id}`);
      load();
    } catch (e) {
      setErr(errMsg(e));
    }
  };

  return (
    <>
      <div className="actions" style={{ justifyContent: 'space-between', marginTop: 0 }}>
        <h2 style={{ margin: 0 }}>My listings</h2>
        <Link className="btn" to="/farmer/new">+ New listing</Link>
      </div>
      {err && <div className="error">{err}</div>}
      <div className="card table-wrap" style={{ marginTop: 16 }}>
        <table>
          <thead><tr><th>Listed</th><th>Waste</th><th>Title</th><th>Available (kg)</th><th>Price/kg</th><th>Location</th><th>Status</th><th /></tr></thead>
          <tbody>
            {rows.map((l) => (
              <tr key={l.id}>
                <td>{fmtDate(l.createdAt)}</td>
                <td>{l.wasteLabel}</td>
                <td>{l.title}</td>
                <td>{num(l.quantityKg, 0)}</td>
                <td>{inr(l.pricePerKg)}</td>
                <td>{[l.city, l.state].filter(Boolean).join(', ')}</td>
                <td><Badge status={l.status} /></td>
                <td>{l.status === 'AVAILABLE' && <button className="btn danger small" onClick={() => close(l.id)}>Close</button>}</td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="8" className="muted">You have not listed any waste yet.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
