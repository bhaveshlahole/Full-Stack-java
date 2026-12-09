import { Routes, Route, Navigate, Outlet } from 'react-router-dom';
import { AuthProvider, useAuth } from './auth/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import Navbar from './components/Navbar';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import HomePage from './pages/HomePage';
import CarListPage from './pages/CarListPage';
import CarDetailPage from './pages/CarDetailPage';
import ComparePage from './pages/ComparePage';
import FavoritesPage from './pages/FavoritesPage';
import ProfilePage from './pages/ProfilePage';
import SellerDashboard from './pages/SellerDashboard';
import SellCarPage from './pages/SellCarPage';
import ChatPage from './pages/ChatPage';
import SavedSearchesPage from './pages/SavedSearchesPage';
import SellerEnquiries from './pages/SellerEnquiries';
import DashboardLayout from './components/DashboardLayout';
import AdminDashboard from './pages/AdminDashboard';
import AdminModeration from './pages/AdminModeration';
import AdminUsers from './pages/AdminUsers';
import AdminTestDrives from './pages/AdminTestDrives';
import AdminCategories from './pages/AdminCategories';
import AdminBanners from './pages/AdminBanners';
import AdminAnnouncements from './pages/AdminAnnouncements';
import AdminReports from './pages/AdminReports';
import AdminReviews from './pages/AdminReviews';
import AdminVerifications from './pages/AdminVerifications';
import AdminSettings from './pages/AdminSettings';

function Layout() {
  return (
    <div className="page">
      <Navbar />
      <main className="main">
        <div className="container">
          <Outlet />
        </div>
      </main>
      <footer className="footer">&copy; 2026 UsedCarHub - Quality Used Cars</footer>
    </div>
  );
}

function HomeLayout() {
  return (
    <div className="page">
      <Navbar />
      <Outlet />
      <footer className="footer">&copy; 2026 UsedCarHub - Quality Used Cars</footer>
    </div>
  );
}

function HomeRedirect() {
  const { role } = useAuth();
  if (role === 'ADMIN') return <Navigate to="/admin" replace />;
  if (role === 'SELLER') return <Navigate to="/seller" replace />;
  return <HomePage />;
}

export default function App() {
  return (
    <AuthProvider>
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />

        <Route element={<HomeLayout />}>
          <Route path="/" element={<HomeRedirect />} />
          <Route path="/cars" element={<CarListPage />} />
          <Route path="/car/:id" element={<CarDetailPage />} />
          <Route path="/compare" element={<ComparePage />} />
        </Route>

        <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
          <Route path="/favorites" element={<FavoritesPage />} />
          <Route path="/profile" element={<ProfilePage />} />
          <Route path="/chat" element={<ChatPage />} />
          <Route path="/saved-searches" element={<SavedSearchesPage />} />
        </Route>

        <Route element={<ProtectedRoute allowedRole="SELLER"><DashboardLayout /></ProtectedRoute>}>
          <Route path="/seller" element={<SellerDashboard />} />
          <Route path="/seller/new" element={<SellCarPage />} />
          <Route path="/seller/edit/:id" element={<SellCarPage />} />
          <Route path="/seller/enquiries" element={<SellerEnquiries />} />
        </Route>

        <Route element={<ProtectedRoute allowedRole="ADMIN"><DashboardLayout /></ProtectedRoute>}>
          <Route path="/admin" element={<AdminDashboard />} />
          <Route path="/admin/new" element={<SellCarPage />} />
            <Route path="/admin/moderation" element={<AdminModeration />} />
            <Route path="/admin/users" element={<AdminUsers />} />
            <Route path="/admin/testdrives" element={<AdminTestDrives />} />
            <Route path="/admin/categories" element={<AdminCategories />} />
            <Route path="/admin/banners" element={<AdminBanners />} />
            <Route path="/admin/announcements" element={<AdminAnnouncements />} />
            <Route path="/admin/reports" element={<AdminReports />} />
            <Route path="/admin/reviews" element={<AdminReviews />} />
            <Route path="/admin/verifications" element={<AdminVerifications />} />
            <Route path="/admin/settings" element={<AdminSettings />} />
        </Route>

        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthProvider>
  );
}