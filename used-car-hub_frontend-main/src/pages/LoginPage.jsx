import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { login } from '../api';

export default function LoginPage() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login: doLogin } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await login(email, password);
      doLogin(res.data);
      navigate(res.data.user.role === 'ADMIN' ? '/admin' : res.data.user.role === 'SELLER' ? '/seller' : '/');
    } catch (err) {
      setError(err.response?.data?.message || 'Login failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-title">&#128663; UsedCarHub</div>
        <div className="login-sub">Buy quality used cars at great deals</div>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="label">Email</label>
            <input className="input" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required placeholder="Enter email" />
          </div>
          <div className="form-group">
            <label className="label">Password</label>
            <input className="input" type="password" value={password} onChange={(e) => setPassword(e.target.value)} required placeholder="Enter password" />
          </div>
          <button className="btn btn-orange btn-block" disabled={loading}>
            {loading ? 'Signing in...' : 'Sign In'}
          </button>
        </form>
        <div className="center mt-16">
          <Link to="/register" style={{ color: 'var(--orange)', fontWeight: 600 }}>New here? Create an account</Link>
        </div>
        <div className="demo-box">
          <strong>Admin:</strong> rutu@usedcarhub.com / bhavesh<br />
          <strong>Seller:</strong> seller@usedcarhub.com / seller123<br />
          <strong>Customer:</strong> customer@usedcarhub.com / customer123
        </div>
      </div>
    </div>
  );
}