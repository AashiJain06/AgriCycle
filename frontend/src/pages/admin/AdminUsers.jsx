import { useEffect, useState } from 'react';
import api, { errMsg } from '../../api';
import Badge from '../../components/Badge.jsx';
import { fmtDate } from '../../utils';

export default function AdminUsers() {
  const [rows, setRows] = useState([]);
  const [role, setRole] = useState('');
  const [ver, setVer] = useState('');
  const [err, setErr] = useState('');

  const load = () => {
    const params = {};
    if (role) params.role = role;
    if (ver) params.verified = ver;
    api.get('/admin/users', { params }).then((r) => setRows(r.data)).catch((e) => setErr(errMsg(e)));
  };
  useEffect(() => { load(); }, [role, ver]);

  const act = async (url) => {
    try {
      await api.put(url);
      load();
    } catch (e) {
      setErr(errMsg(e));
    }
  };

  return (
    <>
      <h2>Users & verification</h2>
      <div className="filters" style={{ maxWidth: 420 }}>
        <select value={role} onChange={(e) => setRole(e.target.value)}>
          <option value="">All roles</option><option value="FARMER">Farmers</option><option value="INDUSTRY">Industries</option>
        </select>
        <select value={ver} onChange={(e) => setVer(e.target.value)}>
          <option value="">Verified + unverified</option><option value="false">Pending verification</option><option value="true">Verified</option>
        </select>
      </div>
      {err && <div className="error">{err}</div>}
      <div className="card table-wrap">
        <table>
          <thead><tr><th>Joined</th><th>Name</th><th>Role</th><th>Email</th><th>Phone</th><th>Details</th><th>Location</th><th>Status</th><th /></tr></thead>
          <tbody>
            {rows.map((u) => (
              <tr key={u.id}>
                <td>{fmtDate(u.createdAt)}</td>
                <td>{u.name}</td>
                <td><Badge status={u.role} /></td>
                <td>{u.email}</td>
                <td>{u.phone}</td>
                <td>{u.role === 'INDUSTRY' ? `${u.companyName || ''} ${u.gstNumber ? '· GST ' + u.gstNumber : ''}` : u.landDetails}</td>
                <td>{[u.city, u.state].filter(Boolean).join(', ')}</td>
                <td>
                  {u.verified ? <span className="badge verified">verified</span> : <span className="badge PENDING">pending</span>}{' '}
                  {u.blocked && <span className="badge blocked">blocked</span>}
                </td>
                <td>
                  <div className="actions" style={{ marginTop: 0 }}>
                    {u.verified
                      ? <button className="btn small secondary" onClick={() => act(`/admin/users/${u.id}/verified?value=false`)}>Unverify</button>
                      : <button className="btn small" onClick={() => act(`/admin/users/${u.id}/verified?value=true`)}>Verify</button>}
                    <button className={`btn small ${u.blocked ? 'secondary' : 'danger'}`} onClick={() => act(`/admin/users/${u.id}/blocked?value=${!u.blocked}`)}>{u.blocked ? 'Unblock' : 'Block'}</button>
                  </div>
                </td>
              </tr>
            ))}
            {rows.length === 0 && <tr><td colSpan="9" className="muted">No users found.</td></tr>}
          </tbody>
        </table>
      </div>
    </>
  );
}
