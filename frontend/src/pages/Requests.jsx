import { useEffect, useState } from 'react';
import api, { errMsg } from '../api';
import { useAuth } from '../AuthContext.jsx';
import RequestCard from '../components/RequestCard.jsx';

/** Farmer: incoming requests.  Industry: my outgoing requests. */
export default function Requests() {
  const { user } = useAuth();
  const farmer = user.role === 'FARMER';
  const [list, setList] = useState([]);
  const [err, setErr] = useState('');
  const [filter, setFilter] = useState('ALL');

  const load = () =>
    api.get(farmer ? '/requests/incoming' : '/requests/outgoing')
      .then((r) => setList(r.data))
      .catch((e) => setErr(errMsg(e)));

  useEffect(() => { load(); }, [farmer]);

  const shown = filter === 'ALL' ? list : list.filter((r) => r.status === filter);

  return (
    <>
      <div className="actions" style={{ justifyContent: 'space-between', marginTop: 0 }}>
        <h2 style={{ margin: 0 }}>{farmer ? 'Purchase requests received' : 'My purchase requests'}</h2>
        <select style={{ width: 180 }} value={filter} onChange={(e) => setFilter(e.target.value)}>
          {['ALL', 'PENDING', 'COUNTERED', 'ACCEPTED', 'COMPLETED', 'REJECTED', 'CANCELLED'].map((s) => <option key={s}>{s}</option>)}
        </select>
      </div>
      {err && <div className="error">{err}</div>}
      {shown.length === 0 && <div className="card" style={{ marginTop: 16 }}><p className="muted">No requests to show.</p></div>}
      <div className="grid" style={{ marginTop: 16 }}>
        {shown.map((r) => <RequestCard key={r.id} r={r} role={user.role} onChange={load} />)}
      </div>
    </>
  );
}
