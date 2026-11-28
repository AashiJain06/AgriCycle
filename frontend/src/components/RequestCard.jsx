import { useState } from 'react';
import api, { errMsg } from '../api';
import { PAYMENT_METHODS, SLOTS, VEHICLES, fmtDate, inr, num } from '../utils';
import Badge from './Badge.jsx';

export default function RequestCard({ r, role, onChange }) {
  const farmer = role === 'FARMER';
  const [err, setErr] = useState('');
  const [busy, setBusy] = useState(false);
  const [counter, setCounter] = useState('');
  const [otp, setOtp] = useState('');
  const [pk, setPk] = useState({ scheduledDate: '', timeSlot: SLOTS[1], vehicleType: VEHICLES[0], vehicleNumber: '', paymentMethod: PAYMENT_METHODS[0] });
  const [rv, setRv] = useState({ rating: 5, reviewText: '' });

  const run = async (fn) => {
    setErr('');
    setBusy(true);
    try {
      await fn();
      await onChange();
    } catch (e) {
      setErr(errMsg(e));
    } finally {
      setBusy(false);
    }
  };

  const post = (path, body) => () => api.post(`/requests/${r.id}/${path}`, body);
  const today = new Date().toISOString().slice(0, 10);
  const price = r.agreedPricePerKg ?? r.counterPricePerKg ?? r.offeredPricePerKg;

  return (
    <div className="card">
      <div className="actions" style={{ justifyContent: 'space-between', marginTop: 0 }}>
        <h3 style={{ margin: 0 }}>{r.listingTitle}</h3>
        <Badge status={r.status} />
      </div>
      <p className="muted" style={{ margin: '4px 0 10px' }}>
        {farmer ? <>From <b>{r.industryName}</b></> : <>Farmer <b>{r.farmerName}</b></>} · {fmtDate(r.createdAt)}
        {r.farmerPhone && !farmer && <> · 📞 {r.farmerPhone}</>}
        {r.industryPhone && farmer && <> · 📞 {r.industryPhone}</>}
      </p>
      <div className="row">
        <div><span className="muted">Quantity</span><br /><b>{num(r.quantityKg, 0)} kg</b></div>
        <div><span className="muted">Offered</span><br /><b>{inr(r.offeredPricePerKg)}/kg</b></div>
        {r.counterPricePerKg != null && <div><span className="muted">Counter offer</span><br /><b>{inr(r.counterPricePerKg)}/kg</b></div>}
        {r.agreedPricePerKg != null && <div><span className="muted">Agreed</span><br /><b>{inr(r.agreedPricePerKg)}/kg</b></div>}
        <div><span className="muted">Deal value</span><br /><b>{inr(price * r.quantityKg)}</b></div>
      </div>
      {r.message && <p className="muted">“{r.message}”</p>}

      {r.pickup && (
        <div className="hint">
          🚚 Pickup <Badge status={r.pickup.status} /> on <b>{fmtDate(r.pickup.scheduledDate)}</b>, {r.pickup.timeSlot} ·{' '}
          {r.pickup.vehicleType} {r.pickup.vehicleNumber} · Payment: {r.pickup.paymentMethod}
        </div>
      )}

      {err && <div className="error">{err}</div>}

      {/* ---------- farmer actions ---------- */}
      {farmer && r.status === 'PENDING' && (
        <div className="actions">
          <button className="btn" disabled={busy} onClick={() => run(post('accept'))}>Accept</button>
          <button className="btn danger" disabled={busy} onClick={() => run(post('reject'))}>Reject</button>
          <input style={{ width: 130 }} type="number" min="0" step="0.1" placeholder="₹/kg counter" value={counter} onChange={(e) => setCounter(e.target.value)} />
          <button className="btn secondary" disabled={busy || !counter} onClick={() => run(post('counter', { pricePerKg: Number(counter) }))}>Counter</button>
        </div>
      )}
      {farmer && r.status === 'COUNTERED' && (
        <div className="actions">
          <span className="muted">Waiting for the industry to accept your counter offer.</span>
          <button className="btn danger small" disabled={busy} onClick={() => run(post('reject'))}>Withdraw / Reject</button>
        </div>
      )}
      {farmer && r.otp && (
        <div style={{ marginTop: 10 }}>
          <div className="muted">Handover OTP - give it to the driver only after the material is loaded:</div>
          <div className="otp">{r.otp}</div>
        </div>
      )}
      {farmer && r.status === 'ACCEPTED' && !r.pickup && <p className="muted">Waiting for the industry to schedule a pickup.</p>}

      {/* ---------- industry actions ---------- */}
      {!farmer && r.status === 'COUNTERED' && (
        <div className="actions">
          <button className="btn" disabled={busy} onClick={() => run(post('accept-counter'))}>Accept {inr(r.counterPricePerKg)}/kg</button>
          <button className="btn danger" disabled={busy} onClick={() => run(post('cancel'))}>Cancel request</button>
        </div>
      )}
      {!farmer && r.status === 'PENDING' && (
        <div className="actions">
          <button className="btn danger small" disabled={busy} onClick={() => run(post('cancel'))}>Cancel request</button>
        </div>
      )}
      {!farmer && r.status === 'ACCEPTED' && !r.pickup && (
        <div style={{ marginTop: 12 }}>
          <b>Schedule pickup</b>
          <div className="filters" style={{ marginTop: 8 }}>
            <input type="date" min={today} value={pk.scheduledDate} onChange={(e) => setPk({ ...pk, scheduledDate: e.target.value })} />
            <select value={pk.timeSlot} onChange={(e) => setPk({ ...pk, timeSlot: e.target.value })}>{SLOTS.map((s) => <option key={s}>{s}</option>)}</select>
            <select value={pk.vehicleType} onChange={(e) => setPk({ ...pk, vehicleType: e.target.value })}>{VEHICLES.map((s) => <option key={s}>{s}</option>)}</select>
            <input placeholder="Vehicle no." value={pk.vehicleNumber} onChange={(e) => setPk({ ...pk, vehicleNumber: e.target.value })} />
            <select value={pk.paymentMethod} onChange={(e) => setPk({ ...pk, paymentMethod: e.target.value })}>{PAYMENT_METHODS.map((s) => <option key={s}>{s}</option>)}</select>
          </div>
          <button className="btn" disabled={busy || !pk.scheduledDate} onClick={() => run(post('pickup', pk))}>Confirm schedule</button>
        </div>
      )}
      {!farmer && r.status === 'ACCEPTED' && r.pickup && r.pickup.status === 'SCHEDULED' && (
        <div className="actions">
          <input style={{ width: 170 }} maxLength={6} placeholder="Enter farmer's OTP" value={otp} onChange={(e) => setOtp(e.target.value)} />
          <button className="btn" disabled={busy || otp.length < 6} onClick={() => run(post('confirm-pickup', { otp }))}>Confirm handover</button>
        </div>
      )}

      {/* ---------- review ---------- */}
      {r.status === 'COMPLETED' && !r.reviewedByMe && (
        <div className="actions">
          <select style={{ width: 110 }} value={rv.rating} onChange={(e) => setRv({ ...rv, rating: Number(e.target.value) })}>
            {[5, 4, 3, 2, 1].map((n) => <option key={n} value={n}>{'★'.repeat(n)}</option>)}
          </select>
          <input style={{ flex: 1 }} placeholder="Write a short review (optional)" value={rv.reviewText} onChange={(e) => setRv({ ...rv, reviewText: e.target.value })} />
          <button className="btn secondary" disabled={busy} onClick={() => run(post('review', rv))}>Submit review</button>
        </div>
      )}
      {r.status === 'COMPLETED' && r.reviewedByMe && <p className="muted">✔ You reviewed this deal.</p>}
    </div>
  );
}
