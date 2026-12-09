import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getMyCars, deleteCar, pauseCar, resumeCar, repostCar, featureCar, getMyEnquiries } from '../api';
import { carImageUrl } from '../api/client';
import Spinner from '../components/Spinner';

export default function SellerDashboard() {
  const [cars, setCars] = useState([]);
  const [enquiries, setEnquiries] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');

  const load = () => {
    setLoading(true);
    Promise.all([getMyCars(), getMyEnquiries()])
      .then(([c, e]) => {
        setCars(c.data);
        setEnquiries(e.data);
      })
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleDelete = async (car) => {
    if (!window.confirm(`Delete ${car.brand} ${car.model}?`)) return;
    await deleteCar(car.carId);
    setMessage('Car deleted.');
    load();
  };

  const handlePause = async (car) => {
    if (car.listingStatus === 'PAUSED') {
      await resumeCar(car.carId);
    } else {
      await pauseCar(car.carId);
    }
    load();
  };

  const handleRepost = async (car) => {
    await repostCar(car.carId);
    setMessage('Listing is live again.');
    load();
  };

  const handleFeature = async (car) => {
    if (!window.confirm('Feature this listing to appear in the Featured section? (Mock payment confirmed)')) return;
    await featureCar(car.carId);
    setMessage('Listing featured!');
    load();
  };

  const active = cars.filter((c) => c.listingStatus === 'APPROVED').length;
  const pending = cars.filter((c) => c.listingStatus === 'PENDING').length;
  const sold = cars.filter((c) => c.listingStatus === 'SOLD').length;

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
        <div>
          <h1 className="page-title">My Listings</h1>
          <p className="page-subtitle">Manage the cars you have posted for sale</p>
        </div>
        <Link to="/seller/new" className="btn btn-orange">+ Post a Car</Link>
      </div>

      {message && <div className="alert alert-success">{message}</div>}

      <div className="stat-cards">
        <div className="stat-card"><div className="stat-value">{cars.length}</div><div className="stat-label">Total Listings</div></div>
        <div className="stat-card"><div className="stat-value">{active}</div><div className="stat-label">Active</div></div>
        <div className="stat-card"><div className="stat-value">{pending}</div><div className="stat-label">Pending Approval</div></div>
        <div className="stat-card"><div className="stat-value">{sold}</div><div className="stat-label">Sold</div></div>
        <div className="stat-card"><div className="stat-value">{enquiries.length}</div><div className="stat-label">Enquiries</div></div>
      </div>

      {loading ? (
        <Spinner />
      ) : cars.length === 0 ? (
        <div className="empty-state">
          You have no listings yet.
          <br />
          <Link to="/seller/new" className="btn btn-orange mt-16">Post your first car</Link>
        </div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Photo</th>
                <th>Car</th>
                <th>Price</th>
                <th>Status</th>
                <th>Views</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {cars.map((car) => {
                const statusClass =
                  car.listingStatus === 'SOLD' ? 'status-sold' :
                  car.listingStatus === 'PENDING' ? 'status-pending' :
                  car.listingStatus === 'REJECTED' ? 'status-sold' :
                  car.listingStatus === 'EXPIRED' ? 'status-sold' :
                  car.listingStatus === 'PAUSED' ? 'status-paused' : 'status-available';
                return (
                  <tr key={car.carId}>
                    <td>
                      {carImageUrl(car) ? (
                        <img className="table-img" src={carImageUrl(car)} alt="" />
                      ) : (
                        <div className="table-img center" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>&#128663;</div>
                      )}
                    </td>
                    <td><strong>{car.brand} {car.model} {car.featured && <span className="badge" style={{ background: 'var(--orange)', color: '#fff' }}>Featured</span>}</strong><br /><span style={{ color: 'var(--muted)', fontSize: 12.5 }}>{car.mfgYear} &middot; {car.kilometers} km</span></td>
                    <td><strong style={{ color: 'var(--orange)' }}>&#8377; {car.price}</strong></td>
                    <td><span className={`status-chip ${statusClass}`}>{car.listingStatus}</span></td>
                    <td>{car.views}</td>
                    <td>
                      <div className="table-actions">
                        <Link to={`/seller/edit/${car.carId}`} className="btn btn-navy">Edit</Link>
                        <button className="btn btn-gray" onClick={() => handlePause(car)}>
                          {car.listingStatus === 'PAUSED' ? 'Resume' : 'Pause'}
                        </button>
                        {car.listingStatus === 'EXPIRED' && (
                          <button className="btn btn-navy" onClick={() => handleRepost(car)}>Repost</button>
                        )}
                        {car.listingStatus === 'APPROVED' && !car.featured && (
                          <button className="btn btn-orange" onClick={() => handleFeature(car)}>Feature</button>
                        )}
                        <button className="btn btn-danger" onClick={() => handleDelete(car)}>Delete</button>
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {enquiries.length > 0 && (
        <>
          <h2 className="section-title">Enquiries on My Cars</h2>
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Date</th><th>Customer</th><th>Mobile</th><th>Car ID</th><th>Remark</th></tr>
              </thead>
              <tbody>
                {enquiries.map((enq) => (
                  <tr key={enq.enquiryId}>
                    <td>{enq.enquiryDate}</td>
                    <td><strong>{enq.customerName}</strong></td>
                    <td>{enq.mobile}</td>
                    <td>{enq.carId}</td>
                    <td>{enq.remark || '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}