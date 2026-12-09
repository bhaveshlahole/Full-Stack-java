import { useEffect, useState } from 'react';
import { getSettings, updateSettings } from '../api';
import Spinner from '../components/Spinner';

export default function AdminSettings() {
  const [settings, setSettings] = useState(null);
  const [featuredPrice, setFeaturedPrice] = useState('');
  const [msg, setMsg] = useState('');

  const load = () => {
    getSettings().then((res) => {
      setSettings(res.data);
      setFeaturedPrice(res.data.featuredPrice);
    });
  };

  useEffect(load, []);

  const handleSave = async (e) => {
    e.preventDefault();
    await updateSettings({ featuredPrice: Number(featuredPrice) });
    setMsg('Settings saved.');
    load();
  };

  if (!settings) return <Spinner />;

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Settings</h1>
      <p className="page-subtitle">Marketplace configuration</p>
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card form-card" style={{ maxWidth: 480 }}>
        <form onSubmit={handleSave}>
          <div className="form-group">
            <label className="label">Featured Listing Price (Rs) - mock</label>
            <input className="input" type="number" value={featuredPrice} onChange={(e) => setFeaturedPrice(e.target.value)} required />
            <p style={{ color: 'var(--muted)', fontSize: 12, marginTop: 4 }}>
              Sellers feature their approved listings for this (mock) price.
            </p>
          </div>
          <button className="btn btn-orange">Save Settings</button>
        </form>
      </div>
    </div>
  );
}