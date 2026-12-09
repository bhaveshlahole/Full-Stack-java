import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getAdminCars, approveCar, rejectCar, setFeatured, adminDeleteCar } from '../api';
import { carImageUrl } from '../api/client';
import Spinner from '../components/Spinner';

export default function AdminModeration() {
  const [tab, setTab] = useState('PENDING');
  const [cars, setCars] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = (status) => {
    setLoading(true);
    getAdminCars(status)
      .then((res) => setCars(res.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load(tab);
  }, [tab]);

  const handleApprove = async (id) => {
    await approveCar(id);
    load(tab);
  };

  const handleReject = async (id) => {
    await rejectCar(id);
    load(tab);
  };

  const handleFeature = async (car) => {
    await setFeatured(car.carId, !car.featured);
    load(tab);
  };

  const handleDelete = async (car) => {
    if (!window.confirm(`Delete ${car.brand} ${car.model}?`)) return;
    await adminDeleteCar(car.carId);
    load(tab);
  };

  const statusClass = (s) =>
    s === 'SOLD' ? 'status-sold' :
    s === 'PENDING' ? 'status-pending' :
    s === 'REJECTED' ? 'status-sold' :
    s === 'PAUSED' ? 'status-paused' : 'status-available';

  return (
    <div className="container">
      <h1 className="page-title">Listing Moderation</h1>
          <p className="page-subtitle">Approve, reject, feature or remove car listings</p>

          <div className="tabs">
            {['PENDING', 'APPROVED', 'REJECTED', 'SOLD', 'PAUSED', 'ALL'].map((t) => (
              <button
                key={t}
                className={`tab ${tab === t ? 'tab-active' : ''}`}
                onClick={() => setTab(t)}
              >
                {t}
              </button>
            ))}
          </div>

          {loading ? (
            <Spinner />
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Photo</th>
                    <th>Car</th>
                    <th>Seller</th>
                    <th>Price</th>
                    <th>Status</th>
                    <th>Featured</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {cars.map((car) => (
                    <tr key={car.carId}>
                      <td>
                        {carImageUrl(car) ? (
                          <img className="table-img" src={carImageUrl(car)} alt="" />
                        ) : (
                          <div className="table-img center" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>&#128663;</div>
                        )}
                      </td>
                      <td>
                        <strong>{car.brand} {car.model}</strong>
                        <br />
                        <span style={{ color: 'var(--muted)', fontSize: 12.5 }}>{car.mfgYear} &middot; {car.kilometers} km &middot; {car.location || '-'}</span>
                      </td>
                      <td>{car.seller?.name || car.ownerName}</td>
                      <td><strong style={{ color: 'var(--orange)' }}>&#8377; {car.price}</strong></td>
                      <td><span className={`status-chip ${statusClass(car.listingStatus)}`}>{car.listingStatus}</span></td>
                      <td>{car.featured ? '&#9733; Yes' : 'No'}</td>
                      <td>
                        <div className="table-actions">
                          {car.listingStatus === 'PENDING' && (
                            <>
                              <button className="btn btn-orange" onClick={() => handleApprove(car.carId)}>Approve</button>
                              <button className="btn btn-danger" onClick={() => handleReject(car.carId)}>Reject</button>
                            </>
                          )}
                          <button className="btn btn-navy" onClick={() => handleFeature(car)}>
                            {car.featured ? 'Unfeature' : 'Feature'}
                          </button>
                          <Link className="btn btn-gray" to={`/car/${car.carId}`}>View</Link>
                          <button className="btn btn-danger" onClick={() => handleDelete(car)}>Delete</button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {cars.length === 0 && <div className="empty-state">No {tab === 'ALL' ? '' : tab + ' '}listings.</div>}
            </div>
          )}
        </div>
  );
}