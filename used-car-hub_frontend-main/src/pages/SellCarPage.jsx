import { useEffect, useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { addCar, updateCar, getCarById } from '../api';
import { carImageUrl } from '../api/client';
import { useAuth } from '../auth/AuthContext';

const emptyForm = {
  brand: '',
  model: '',
  mfgYear: '',
  kilometers: '',
  fuleType: 'Petrol',
  price: '',
  colour: '',
  ownerName: '',
  mobile: '',
  transmission: 'Manual',
  condition: 'Good',
  description: '',
  location: '',
};

export default function SellCarPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const { role } = useAuth();
  const home = role === 'ADMIN' ? '/admin' : '/seller';

  const [form, setForm] = useState(emptyForm);
  const [images, setImages] = useState([]);
  const [previews, setPreviews] = useState([]);
  const [existingPreview, setExistingPreview] = useState(null);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [loading, setLoading] = useState(isEdit);

  useEffect(() => {
    if (!isEdit) return;
    getCarById(id)
      .then((res) => {
        const c = res.data.car;
        setForm({
          brand: c.brand, model: c.model, mfgYear: c.mfgYear,
          kilometers: c.kilometers, fuleType: c.fuleType, price: c.price,
          colour: c.colour, ownerName: c.ownerName, mobile: c.mobile,
          transmission: c.transmission || 'Manual', condition: c.condition || 'Good',
          description: c.description || '', location: c.location || '',
        });
        setExistingPreview(carImageUrl(c));
      })
      .finally(() => setLoading(false));
  }, [id, isEdit]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleImages = (e) => {
    const files = Array.from(e.target.files).slice(0, 8);
    setImages(files);
    setPreviews(files.map((f) => URL.createObjectURL(f)));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSaving(true);
    try {
      const fd = new FormData();
      Object.keys(form).forEach((key) => fd.append(key, form[key]));
      images.forEach((img) => fd.append('images', img));

      if (isEdit) {
        await updateCar(id, fd);
      } else {
        await addCar(fd);
      }
      navigate(home);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save car. Please check all fields.');
    } finally {
      setSaving(false);
    }
  };

  if (loading) return <div className="container" />;

  return (
    <div className="container">
      <Link to={home} className="btn btn-gray mb-16">&larr; Back to My Listings</Link>
          <h1 className="page-title">{isEdit ? 'Edit Car Listing' : role === 'ADMIN' ? 'Add Car to Marketplace' : 'Post Your Car for Sale'}</h1>
          <p className="page-subtitle">
            {isEdit
              ? 'Update the car details. Your listing stays live with the changes.'
              : 'Fill in the details and upload photos. Your car goes live on the marketplace immediately.'}
          </p>

          <div className="form-card" style={{ maxWidth: 700 }}>
            {error && <div className="alert alert-error">{error}</div>}
            <form onSubmit={handleSubmit}>
              <div className="form-grid">
                <div className="form-group">
                  <label className="label">Brand *</label>
                  <input className="input" name="brand" value={form.brand} onChange={handleChange} required placeholder="e.g. Maruti Suzuki" />
                </div>
                <div className="form-group">
                  <label className="label">Model *</label>
                  <input className="input" name="model" value={form.model} onChange={handleChange} required placeholder="e.g. Swift VXI" />
                </div>
                <div className="form-group">
                  <label className="label">Year *</label>
                  <input className="input" name="mfgYear" type="number" min="1980" max="2026" value={form.mfgYear} onChange={handleChange} required placeholder="e.g. 2020" />
                </div>
                <div className="form-group">
                  <label className="label">Kilometers Driven *</label>
                  <input className="input" name="kilometers" type="number" min="0" value={form.kilometers} onChange={handleChange} required placeholder="e.g. 45000" />
                </div>
                <div className="form-group">
                  <label className="label">Fuel Type *</label>
                  <select className="select" name="fuleType" value={form.fuleType} onChange={handleChange} required>
                    <option value="Petrol">Petrol</option>
                    <option value="Diesel">Diesel</option>
                    <option value="CNG">CNG</option>
                    <option value="Electric">Electric</option>
                    <option value="Hybrid">Hybrid</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="label">Transmission *</label>
                  <select className="select" name="transmission" value={form.transmission} onChange={handleChange} required>
                    <option value="Manual">Manual</option>
                    <option value="Automatic">Automatic</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="label">Price (INR) *</label>
                  <input className="input" name="price" value={form.price} onChange={handleChange} required placeholder="e.g. 450000" />
                </div>
                <div className="form-group">
                  <label className="label">Colour *</label>
                  <input className="input" name="colour" value={form.colour} onChange={handleChange} required placeholder="e.g. White" />
                </div>
                <div className="form-group">
                  <label className="label">Condition *</label>
                  <select className="select" name="condition" value={form.condition} onChange={handleChange} required>
                    <option value="Excellent">Excellent</option>
                    <option value="Good">Good</option>
                    <option value="Fair">Fair</option>
                  </select>
                </div>
                <div className="form-group">
                  <label className="label">Location *</label>
                  <input className="input" name="location" value={form.location} onChange={handleChange} required placeholder="e.g. Mumbai" />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="label">Owner Name *</label>
                  <input className="input" name="ownerName" value={form.ownerName} onChange={handleChange} required placeholder="Owner name" />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="label">Owner Mobile *</label>
                  <input className="input" name="mobile" value={form.mobile} onChange={handleChange} required placeholder="10 digit mobile" />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="label">Description</label>
                  <textarea className="textarea" rows="4" name="description" value={form.description} onChange={handleChange} placeholder="Tell buyers about the car - service history, features, condition details..." />
                </div>
                <div className="form-group" style={{ gridColumn: '1 / -1' }}>
                  <label className="label">Photos (up to 8)</label>
                  <input className="input" type="file" accept="image/*" multiple onChange={handleImages} />
                  {existingPreview && !images.length && (
                    <img src={existingPreview} alt="Current" style={{ marginTop: 10, width: '100%', maxHeight: 180, objectFit: 'cover', borderRadius: 8 }} />
                  )}
                  {previews.length > 0 && (
                    <div className="thumb-row" style={{ marginTop: 10 }}>
                      {previews.map((p, idx) => (
                        <img key={idx} className="thumb thumb-active" src={p} alt="" />
                      ))}
                    </div>
                  )}
                </div>
              </div>
              <button className="btn btn-orange btn-block" disabled={saving}>
                {saving ? 'Saving...' : isEdit ? 'Save Changes' : 'Post Car'}
              </button>
            </form>
          </div>
    </div>
  );
}