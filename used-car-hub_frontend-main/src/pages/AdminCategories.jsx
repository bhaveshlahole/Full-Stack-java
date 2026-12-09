import { useEffect, useState } from 'react';
import { getAdminCategories, addAdminBrand, updateAdminBrand, deleteAdminBrand, getAdminLocations, addAdminLocation, updateAdminLocation, deleteAdminLocation } from '../api';
import Spinner from '../components/Spinner';

export default function AdminCategories() {
  const [brands, setBrands] = useState([]);
  const [locations, setLocations] = useState([]);
  const [loading, setLoading] = useState(true);

  const [newBrand, setNewBrand] = useState('');
  const [newLocation, setNewLocation] = useState('');
  const [editBrandId, setEditBrandId] = useState(null);
  const [editBrandName, setEditBrandName] = useState('');
  const [editLocationId, setEditLocationId] = useState(null);
  const [editLocationName, setEditLocationName] = useState('');
  const [msg, setMsg] = useState('');

  const load = () => {
    setLoading(true);
    Promise.all([getAdminCategories(), getAdminLocations()])
      .then(([b, l]) => {
        setBrands(b.data);
        setLocations(l.data);
      })
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleAddBrand = async (e) => {
    e.preventDefault();
    await addAdminBrand(newBrand.trim());
    setNewBrand('');
    setMsg('Brand added.');
    load();
  };

  const handleEditBrand = async (e) => {
    e.preventDefault();
    await updateAdminBrand(editBrandId, editBrandName.trim());
    setEditBrandId(null);
    setMsg('Brand updated.');
    load();
  };

  const handleAddLocation = async (e) => {
    e.preventDefault();
    await addAdminLocation(newLocation.trim());
    setNewLocation('');
    setMsg('Location added.');
    load();
  };

  const handleEditLocation = async (e) => {
    e.preventDefault();
    await updateAdminLocation(editLocationId, editLocationName.trim());
    setEditLocationId(null);
    setMsg('Location updated.');
    load();
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Categories</h1>
      <p className="page-subtitle">Manage car brands and cities shown across the marketplace</p>
      {msg && <div className="alert alert-success">{msg}</div>}

      {loading ? <Spinner /> : (
        <div className="two-col-grid">
          <div className="card" style={{ padding: 20 }}>
            <h3 style={{ color: 'var(--navy)', marginBottom: 12 }}>Brands</h3>
            <form onSubmit={handleAddBrand} className="inline-form">
              <input className="input" value={newBrand} onChange={(e) => setNewBrand(e.target.value)} placeholder="New brand name" required />
              <button className="btn btn-orange">Add</button>
            </form>
            <ul className="admin-list">
              {brands.map((b) => (
                <li key={b.brandId}>
                  {editBrandId === b.brandId ? (
                    <form onSubmit={handleEditBrand} className="inline-form">
                      <input className="input" value={editBrandName} onChange={(e) => setEditBrandName(e.target.value)} required />
                      <button className="btn btn-navy">Save</button>
                    </form>
                  ) : (
                    <>
                      <span>{b.name}</span>
                      <span className="table-actions">
                        <button className="btn btn-gray" onClick={() => { setEditBrandId(b.brandId); setEditBrandName(b.name); }}>Edit</button>
                        <button className="btn btn-danger" onClick={async () => { await deleteAdminBrand(b.brandId); setMsg('Brand deleted.'); load(); }}>Delete</button>
                      </span>
                    </>
                  )}
                </li>
              ))}
            </ul>
          </div>

          <div className="card" style={{ padding: 20 }}>
            <h3 style={{ color: 'var(--navy)', marginBottom: 12 }}>Locations</h3>
            <form onSubmit={handleAddLocation} className="inline-form">
              <input className="input" value={newLocation} onChange={(e) => setNewLocation(e.target.value)} placeholder="New city name" required />
              <button className="btn btn-orange">Add</button>
            </form>
            <ul className="admin-list">
              {locations.map((l) => (
                <li key={l.locationId}>
                  {editLocationId === l.locationId ? (
                    <form onSubmit={handleEditLocation} className="inline-form">
                      <input className="input" value={editLocationName} onChange={(e) => setEditLocationName(e.target.value)} required />
                      <button className="btn btn-navy">Save</button>
                    </form>
                  ) : (
                    <>
                      <span>{l.name}</span>
                      <span className="table-actions">
                        <button className="btn btn-gray" onClick={() => { setEditLocationId(l.locationId); setEditLocationName(l.name); }}>Edit</button>
                        <button className="btn btn-danger" onClick={async () => { await deleteAdminLocation(l.locationId); setMsg('Location deleted.'); load(); }}>Delete</button>
                      </span>
                    </>
                  )}
                </li>
              ))}
            </ul>
          </div>
        </div>
      )}
    </div>
  );
}