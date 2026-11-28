import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';

export default function Notifications() {
  const [list, setList] = useState([]);
  const [err, setErr] = useState('');

  const load = () => api.get('/notifications').then((r) => setList(r.data)).catch((e) => setErr(errMsg(e)));
  useEffect(() => { load(); }, []);

  const readAll = async () => {
    await api.post('/notifications/read-all');
    load();
  };

  return (
    <div className="card">
      <div className="actions" style={{ justifyContent: 'space-between', marginTop: 0 }}>
        <h2 style={{ margin: 0 }}>Notifications</h2>
        <button className="btn small secondary" onClick={readAll}>Mark all as read</button>
      </div>
      {err && <div className="error">{err}</div>}
      {list.length === 0 && <p className="muted">Nothing here yet.</p>}
      {list.map((n) => (
        <div key={n.id} style={{ padding: '10px 0', borderBottom: '1px solid var(--border)', fontWeight: n.seen ? 400 : 700 }}>
          {n.message}
          <div className="muted">{new Date(n.createdAt).toLocaleString('en-IN')}</div>
        </div>
      ))}
    </div>
  );
}
