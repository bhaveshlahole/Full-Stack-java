import { NavLink, Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import Navbar from './Navbar';

const adminMenu = [
  { to: '/admin', label: 'Dashboard', icon: '\uD83D\uDCCA', end: true },
  { to: '/admin/new', label: 'Post a Car', icon: '\u2795' },
  { to: '/admin/moderation', label: 'Moderation', icon: '\u2705' },
  { to: '/admin/users', label: 'Users', icon: '\uD83D\uDC65' },
  { to: '/admin/testdrives', label: 'Leads', icon: '\uD83D\uDCDE' },
  { to: '/admin/categories', label: 'Categories', icon: '\uD83C\uDFAF' },
  { to: '/admin/banners', label: 'Banners', icon: '\uD83D\uDDBC\uFE0F' },
  { to: '/admin/announcements', label: 'Announcements', icon: '\uD83D\uDCE2' },
  { to: '/admin/reports', label: 'Reports', icon: '\u26A0\uFE0F' },
  { to: '/admin/reviews', label: 'Reviews', icon: '\u2B50' },
  { to: '/admin/verifications', label: 'Verifications', icon: '\uD83D\uDD10' },
  { to: '/admin/settings', label: 'Settings', icon: '\u2699\uFE0F' },
];

const sellerMenu = [
  { to: '/seller', label: 'My Listings', icon: '\uD83D\uDE98', end: true },
  { to: '/seller/new', label: 'Post a Car', icon: '\u2795' },
  { to: '/seller/enquiries', label: 'Enquiries', icon: '\uD83D\uDCE8' },
  { to: '/chat', label: 'Messages', icon: '\uD83D\uDCAC' },
  { to: '/profile', label: 'Verify Profile', icon: '\uD83D\uDD10' },
];

export default function DashboardLayout() {
  const { role } = useAuth();
  const location = useLocation();
  const menu = role === 'ADMIN' ? adminMenu : sellerMenu;

  return (
    <div className="dash-shell">
      <Navbar />
      <div className="dash-body">
        <aside className="dash-sidebar">
          <div className="dash-sidebar-title">
            {role === 'ADMIN' ? 'Admin Panel' : 'Seller Panel'}
          </div>
          <nav className="dash-menu">
            {menu.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) => `dash-menu-item ${isActive ? 'active' : ''}`}
              >
                <span className="dash-menu-icon">{item.icon}</span>
                {item.label}
              </NavLink>
            ))}
          </nav>
          <div className="dash-sidebar-foot">
            <NavLink to="/" className="dash-menu-item">
              <span className="dash-menu-icon">&#127968;</span>
              Back to Site
            </NavLink>
          </div>
        </aside>
        <main className="dash-content">
          <div className="page-fade" key={location.pathname}>
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}