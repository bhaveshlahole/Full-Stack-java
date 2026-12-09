import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import NotificationBell from './NotificationBell';
import ChatBell from './ChatBell';

export default function Navbar() {
  const { user, role, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  return (
    <nav className="navbar">
      <div className="container navbar-inner">
        <Link to="/" className="brand">
          <span className="dot">&#128663;</span>
          UsedCarHub
        </Link>
        <div className="nav-user">
          <div className="nav-links">
            <Link to="/">Browse Cars</Link>
            {user && <Link to="/favorites">Favorites</Link>}
            {user && <Link to="/saved-searches">Saved Searches</Link>}
            {(role === 'SELLER' || role === 'ADMIN') && (
              <Link to={role === 'ADMIN' ? '/admin/new' : '/seller/new'} className="nav-add-car">
                + Add Car
              </Link>
            )}
          </div>
          {user && <ChatBell />}
          {user && <NotificationBell />}
          {user ? (
            <>
              <span className="badge">{role}</span>
              <span>{user.name}</span>
              <Link to="/profile" className="btn btn-gray">Profile</Link>
              <button className="btn btn-gray" onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login" className="btn btn-orange">Login</Link>
              <Link to="/register" className="btn btn-gray">Register</Link>
            </>
          )}
        </div>
      </div>
    </nav>
  );
}