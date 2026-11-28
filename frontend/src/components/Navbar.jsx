import { useEffect, useState } from 'react';
import { Link, NavLink, useNavigate } from 'react-router-dom';
import api from '../api';
import { homeFor, useAuth } from '../AuthContext.jsx';
import { useLang } from '../i18n.jsx';

const LINKS = {
  FARMER: [
    ['/farmer', 'Dashboard'],
    ['/farmer/new', 'List Waste'],
    ['/farmer/listings', 'My Listings'],
    ['/farmer/requests', 'Requests'],
    ['/transactions', 'Transactions'],
  ],
  INDUSTRY: [
    ['/industry', 'Dashboard'],
    ['/industry/search', 'Search Waste'],
    ['/industry/requests', 'Requests'],
    ['/transactions', 'Transactions'],
  ],
  ADMIN: [
    ['/admin', 'Analytics'],
    ['/admin/users', 'Users'],
    ['/admin/listings', 'Listings'],
    ['/admin/transactions', 'Transactions'],
  ],
};

export default function Navbar() {
  const { user, logout } = useAuth();
  const { lang, setLang, t } = useLang();
  const navigate = useNavigate();
  const [unread, setUnread] = useState(0);

  useEffect(() => {
    if (!user) return undefined;
    let alive = true;
    const load = () =>
      api
        .get('/notifications')
        .then((r) => alive && setUnread(r.data.filter((n) => !n.seen).length))
        .catch(() => {});
    load();
    const id = setInterval(load, 30000);
    return () => {
      alive = false;
      clearInterval(id);
    };
  }, [user]);

  return (
    <nav className="nav">
      <Link to={user ? homeFor(user.role) : '/'} className="brand">🌾 AgriLoop</Link>
      {user && LINKS[user.role].map(([to, label]) => (
        <NavLink key={to} to={to} end className={({ isActive }) => (isActive ? 'active' : '')}>
          {t(label)}
        </NavLink>
      ))}
      <span className="spacer" />
      <button onClick={() => setLang(lang === 'en' ? 'hi' : 'en')}>{lang === 'en' ? 'हिन्दी' : 'English'}</button>
      {user ? (
        <>
          <Link to="/notifications" className="bell" title={t('Notifications')}>
            🔔{unread > 0 && <span className="count">{unread}</span>}
          </Link>
          <Link to="/profile">{user.name}</Link>
          <button onClick={() => { logout(); navigate('/'); }}>{t('Logout')}</button>
        </>
      ) : (
        <>
          <Link to="/login">{t('Login')}</Link>
          <Link to="/register">{t('Register')}</Link>
        </>
      )}
    </nav>
  );
}
