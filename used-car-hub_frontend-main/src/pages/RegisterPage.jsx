import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { register } from '../api';

export default function RegisterPage() {
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '', role: 'CUSTOMER' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const { login: doLogin } = useAuth();
  const navigate = useNavigate();

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await register(form);
      doLogin(res.data);
      navigate(res.data.user.role === 'SELLER' ? '/seller' : '/');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-title">Create Account</div>
        <div className="login-sub">Join UsedCarHub as a buyer or seller</div>
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="label">Full Name</label>
            <input className="input" name="name" value={form.name} onChange={handleChange} required placeholder="Your name" />
          </div>
          <div className="form-group">
            <label className="label">Email</label>
            <input className="input" type="email" name="email" value={form.email} onChange={handleChange} required placeholder="you@example.com" />
          </div>
          <div className="form-group">
            <label className="label">Mobile Number</label>
            <input className="input" name="phone" value={form.phone} onChange={handleChange} required placeholder="10 digit mobile" />
          </div>
          <div className="form-group">
            <label className="label">Password</label>
            <input className="input" type="password" name="password" value={form.password} onChange={handleChange} required placeholder="Choose a password" />
          </div>
          <div className="form-group">
            <label className="label">Register As</label>
            <select className="select" name="role" value={form.role} onChange={handleChange}>
              <option value="CUSTOMER">Customer (buyer)</option>
              <option value="SELLER">Seller</option>
            </select>
          </div>
          <button className="btn btn-orange btn-block" disabled={loading}>
            {loading ? 'Creating...' : 'Register'}
          </button>
        </form>
        <div className="center mt-16">
          <Link to="/login" style={{ color: 'var(--orange)', fontWeight: 600 }}>Already have an account? Login</Link>
        </div>
      </div>
    </div>
  );
}