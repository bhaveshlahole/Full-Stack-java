import { useEffect, useState } from 'react';
import { getAllBanners, addBanner, setBannerActive, deleteBanner } from '../api';
import { uploadUrl } from '../api/client';
import Spinner from '../components/Spinner';

export default function AdminBanners() {
  const [banners, setBanners] = useState([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');

  const [title, setTitle] = useState('');
  const [linkUrl, setLinkUrl] = useState('');
  const [imageFile, setImageFile] = useState(null);

  const load = () => {
    setLoading(true);
    getAllBanners().then((res) => setBanners(res.data)).finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleAdd = async (e) => {
    e.preventDefault();
    if (!imageFile) {
      alert('Please choose a banner image');
      return;
    }
    const formData = new FormData();
    formData.append('image', imageFile);
    try {
      const up = await fetch(`${import.meta.env.VITE_API_URL || 'http://localhost:8081/api'}/banners`, {
        method: 'POST',
        headers: { Authorization: `Bearer ${localStorage.getItem('usedcar-token')}` },
        body: formData,
      });
      if (!up.ok) throw new Error('upload failed');
      const data = await up.json();
      setBanners([data, ...banners]);
      setMsg('Banner uploaded.');
    } catch {
      alert('Failed to upload banner.');
    }
    setTitle('');
    setLinkUrl('');
    setImageFile(null);
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Banners</h1>
      <p className="page-subtitle">Homepage promotional banners</p>
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card" style={{ padding: 20, marginBottom: 24 }}>
        <h3 style={{ color: 'var(--navy)', marginBottom: 12 }}>Upload New Banner</h3>
        <form onSubmit={handleAdd} className="form-grid">
          <div>
            <label className="label">Title</label>
            <input className="input" value={title} onChange={(e) => setTitle(e.target.value)} required />
          </div>
          <div>
            <label className="label">Image (jpg/png)</label>
            <input className="input" type="file" accept=".jpg,.jpeg,.png" onChange={(e) => setImageFile(e.target.files?.[0] || null)} required />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <label className="label">Link URL (optional)</label>
            <input className="input" value={linkUrl} onChange={(e) => setLinkUrl(e.target.value)} placeholder="/cars?brand=Maruti%20Suzuki" />
          </div>
          <div style={{ gridColumn: '1 / -1' }}>
            <button className="btn btn-orange">Upload Banner</button>
          </div>
        </form>
      </div>

      {loading ? (
        <Spinner />
      ) : banners.length === 0 ? (
        <div className="empty-state">No banners yet.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Image</th><th>Title</th><th>Link</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {banners.map((b) => (
                <tr key={b.bannerId}>
                  <td><img className="table-img" src={uploadUrl(b.imageUrl)} alt="" style={{ width: 120 }} /></td>
                  <td><strong>{b.title}</strong></td>
                  <td>{b.linkUrl || '-'}</td>
                  <td><span className={`status-chip ${b.active ? 'status-available' : 'status-paused'}`}>{b.active ? 'Active' : 'Hidden'}</span></td>
                  <td>
                    <div className="table-actions">
                      <button className="btn btn-gray" onClick={async () => { await setBannerActive(b.bannerId, !b.active); load(); }}>{b.active ? 'Hide' : 'Show'}</button>
                      <button className="btn btn-danger" onClick={async () => { await deleteBanner(b.bannerId); load(); }}>Delete</button>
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