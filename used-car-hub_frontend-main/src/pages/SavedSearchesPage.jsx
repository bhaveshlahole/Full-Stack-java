import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getSavedSearches, saveSearch, deleteSavedSearch, getCategories, getLocations } from '../api';
import Spinner from '../components/Spinner';

export default function SavedSearchesPage() {
  const [searches, setSearches] = useState([]);
  const [brands, setBrands] = useState([]);
  const [locations, setLocations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');

  const [keyword, setKeyword] = useState('');
  const [brand, setBrand] = useState('');
  const [fuelType, setFuelType] = useState('');
  const [minPrice, setMinPrice] = useState('');
  const [maxPrice, setMaxPrice] = useState('');

  const load = () => {
    setLoading(true);
    Promise.all([getSavedSearches(), getCategories(), getLocations()])
      .then(([s, b, l]) => {
        setSearches(s.data);
        setBrands(b.data);
        setLocations(l.data);
      })
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleSave = async (e) => {
    e.preventDefault();
    try {
      await saveSearch({
        keyword: keyword || null,
        brand: brand || null,
        fuelType: fuelType || null,
        minPrice: minPrice ? Number(minPrice) : null,
        maxPrice: maxPrice ? Number(maxPrice) : null,
      });
      setMsg('Saved search created. You will be notified when a matching car is listed.');
      setKeyword(''); setBrand(''); setFuelType(''); setMinPrice(''); setMaxPrice('');
      load();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to save search.');
    }
  };

  const handleDelete = async (id) => {
    await deleteSavedSearch(id);
    load();
  };

  const queryFor = (s) => {
    const p = new URLSearchParams();
    if (s.keyword) p.set('keyword', s.keyword);
    if (s.brand) p.set('brand', s.brand);
    if (s.fuelType) p.set('fuelType', s.fuelType);
    if (s.minPrice) p.set('minPrice', s.minPrice);
    if (s.maxPrice) p.set('maxPrice', s.maxPrice);
    return '/cars?' + p.toString();
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Saved Searches</h1>
      <p className="page-subtitle">Get notified when new cars match your criteria</p>

      <div className="form-card" style={{ maxWidth: 600, margin: 0, marginBottom: 24 }}>
        {msg && <div className="alert alert-success">{msg}</div>}
        <form onSubmit={handleSave} className="form-grid">
          <div>
            <label className="label">Keyword</label>
            <input className="input" value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="e.g. Swift" />
          </div>
          <div>
            <label className="label">Brand</label>
            <select className="select" value={brand} onChange={(e) => setBrand(e.target.value)}>
              <option value="">Any</option>
              {brands.map((b) => <option key={b.brandId} value={b.name}>{b.name}</option>)}
            </select>
          </div>
          <div>
            <label className="label">Fuel Type</label>
            <select className="select" value={fuelType} onChange={(e) => setFuelType(e.target.value)}>
              <option value="">Any</option>
              <option>Petrol</option>
              <option>Diesel</option>
              <option>CNG</option>
              <option>Electric</option>
            </select>
          </div>
          <div>
            <label className="label">Max Price (Rs)</label>
            <input className="input" type="number" value={maxPrice} onChange={(e) => setMaxPrice(e.target.value)} placeholder="e.g. 500000" />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <button className="btn btn-orange">Save Search</button>
          </div>
        </form>
      </div>

      {loading ? (
        <Spinner />
      ) : searches.length === 0 ? (
        <div className="empty-state">No saved searches yet.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Criteria</th><th>Created</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {searches.map((s) => (
                <tr key={s.searchId}>
                  <td>
                    <strong>
                      {[s.brand, s.keyword, s.fuelType].filter(Boolean).join(' ') || 'Any car'}
                    </strong>
                    <div style={{ color: 'var(--muted)', fontSize: 12.5 }}>
                      {(s.minPrice ? `Rs ${s.minPrice}+ ` : '') + (s.maxPrice ? `up to Rs ${s.maxPrice}` : 'Any price')}
                    </div>
                  </td>
                  <td>{s.createdAt}</td>
                  <td>
                    <div className="table-actions">
                      <Link to={queryFor(s)} className="btn btn-navy">Search</Link>
                      <button className="btn btn-danger" onClick={() => handleDelete(s.searchId)}>Delete</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}