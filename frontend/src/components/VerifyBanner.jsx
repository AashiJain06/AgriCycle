import { useAuth } from '../AuthContext.jsx';

export default function VerifyBanner() {
  const { user, refresh } = useAuth();
  if (!user || user.role === 'ADMIN' || user.verified) return null;
  return (
    <div className="banner">
      ⏳ Your account is <b>waiting for admin verification</b>. You can browse, but you cannot list waste or send
      requests until it is verified.{' '}
      <button className="btn small secondary" onClick={refresh}>Check status</button>
    </div>
  );
}
