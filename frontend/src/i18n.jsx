import { createContext, useContext, useState } from 'react';

// English text is the key. Anything missing here simply stays in English.
const hi = {
  Home: 'होम',
  Dashboard: 'डैशबोर्ड',
  'List Waste': 'कचरा सूचीबद्ध करें',
  'My Listings': 'मेरी लिस्टिंग',
  Requests: 'अनुरोध',
  Transactions: 'लेन-देन',
  'Search Waste': 'कचरा खोजें',
  Users: 'उपयोगकर्ता',
  Listings: 'लिस्टिंग',
  Analytics: 'विश्लेषण',
  Login: 'लॉगिन',
  Register: 'रजिस्टर',
  Logout: 'लॉगआउट',
  Profile: 'प्रोफ़ाइल',
  'Total Earned': 'कुल कमाई',
  'Waste Sold (kg)': 'बेचा गया कचरा (किग्रा)',
  'CO₂ Saved (kg)': 'बचाया गया CO₂ (किग्रा)',
  'Green Score': 'ग्रीन स्कोर',
  'Active Listings': 'सक्रिय लिस्टिंग',
  'Pending Requests': 'लंबित अनुरोध',
  'Turn crop waste into income': 'फसल अवशेष को कमाई में बदलें',
  'Get Started': 'शुरू करें',
  'In season now': 'अभी सीज़न में',
  Accept: 'स्वीकार करें',
  Reject: 'अस्वीकार करें',
  Counter: 'काउंटर ऑफ़र',
  Notifications: 'सूचनाएँ',
};

const LangCtx = createContext({ lang: 'en', setLang: () => {}, t: (s) => s });

export function LangProvider({ children }) {
  const [lang, setLangState] = useState(localStorage.getItem('lang') || 'en');
  const setLang = (l) => {
    localStorage.setItem('lang', l);
    setLangState(l);
  };
  const t = (s) => (lang === 'hi' && hi[s]) || s;
  return <LangCtx.Provider value={{ lang, setLang, t }}>{children}</LangCtx.Provider>;
}

export const useLang = () => useContext(LangCtx);
