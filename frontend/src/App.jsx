import { Navigate, Route, Routes } from 'react-router-dom';
import Navbar from './components/Navbar.jsx';
import VerifyBanner from './components/VerifyBanner.jsx';
import ProtectedRoute from './components/ProtectedRoute.jsx';
import { homeFor, useAuth } from './AuthContext.jsx';
import Landing from './pages/Landing.jsx';
import Login from './pages/Login.jsx';
import Register from './pages/Register.jsx';
import Profile from './pages/Profile.jsx';
import Notifications from './pages/Notifications.jsx';
import Transactions from './pages/Transactions.jsx';
import Requests from './pages/Requests.jsx';
import FarmerDashboard from './pages/farmer/FarmerDashboard.jsx';
import CreateListing from './pages/farmer/CreateListing.jsx';
import MyListings from './pages/farmer/MyListings.jsx';
import IndustryDashboard from './pages/industry/IndustryDashboard.jsx';
import SearchWaste from './pages/industry/SearchWaste.jsx';
import ListingDetail from './pages/industry/ListingDetail.jsx';
import AdminAnalytics from './pages/admin/AdminAnalytics.jsx';
import AdminUsers from './pages/admin/AdminUsers.jsx';
import AdminListings from './pages/admin/AdminListings.jsx';
import AdminTransactions from './pages/admin/AdminTransactions.jsx';

export default function App() {
  const { user } = useAuth();
  const F = ['FARMER'];
  const I = ['INDUSTRY'];
  const A = ['ADMIN'];
  const FI = ['FARMER', 'INDUSTRY'];

  return (
    <>
      <Navbar />
      <div className="container">
        <VerifyBanner />
        <Routes>
          <Route path="/" element={user ? <Navigate to={homeFor(user.role)} replace /> : <Landing />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />

          <Route path="/farmer" element={<ProtectedRoute roles={F}><FarmerDashboard /></ProtectedRoute>} />
          <Route path="/farmer/new" element={<ProtectedRoute roles={F}><CreateListing /></ProtectedRoute>} />
          <Route path="/farmer/listings" element={<ProtectedRoute roles={F}><MyListings /></ProtectedRoute>} />
          <Route path="/farmer/requests" element={<ProtectedRoute roles={F}><Requests /></ProtectedRoute>} />

          <Route path="/industry" element={<ProtectedRoute roles={I}><IndustryDashboard /></ProtectedRoute>} />
          <Route path="/industry/search" element={<ProtectedRoute roles={I}><SearchWaste /></ProtectedRoute>} />
          <Route path="/industry/listing/:id" element={<ProtectedRoute roles={I}><ListingDetail /></ProtectedRoute>} />
          <Route path="/industry/requests" element={<ProtectedRoute roles={I}><Requests /></ProtectedRoute>} />

          <Route path="/admin" element={<ProtectedRoute roles={A}><AdminAnalytics /></ProtectedRoute>} />
          <Route path="/admin/users" element={<ProtectedRoute roles={A}><AdminUsers /></ProtectedRoute>} />
          <Route path="/admin/listings" element={<ProtectedRoute roles={A}><AdminListings /></ProtectedRoute>} />
          <Route path="/admin/transactions" element={<ProtectedRoute roles={A}><AdminTransactions /></ProtectedRoute>} />

          <Route path="/transactions" element={<ProtectedRoute roles={FI}><Transactions /></ProtectedRoute>} />
          <Route path="/notifications" element={<ProtectedRoute><Notifications /></ProtectedRoute>} />
          <Route path="/profile" element={<ProtectedRoute><Profile /></ProtectedRoute>} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </div>
    </>
  );
}
