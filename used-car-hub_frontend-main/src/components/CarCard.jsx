import { Link } from 'react-router-dom';
import { carImageUrl } from '../api/client';

export default function CarCard({ car }) {
  const img = carImageUrl(car);
  const status = car.listingStatus;

  const statusClass =
    status === 'SOLD' ? 'status-sold' :
    status === 'PENDING' ? 'status-pending' :
    status === 'REJECTED' ? 'status-sold' :
    status === 'PAUSED' ? 'status-paused' :
    'status-available';

  return (
    <div className="card car-card">
      {img ? (
        <img className="car-img" src={img} alt={`${car.brand} ${car.model}`} />
      ) : (
        <div className="car-img-placeholder">&#128663;</div>
      )}
      <div className="car-body">
        <div className="car-title">
          {car.brand} {car.model}
          {car.featured && <span className="featured-star" title="Featured">&#9733;</span>}
        </div>
        <div className="car-price">&#8377; {car.price}</div>
        <div className="car-meta">
          <span className="meta-chip">{car.mfgYear}</span>
          <span className="meta-chip">{car.kilometers} km</span>
          <span className="meta-chip">{car.fuleType}</span>
          {car.transmission && <span className="meta-chip">{car.transmission}</span>}
          {car.location && <span className="meta-chip">&#128205; {car.location}</span>}
        </div>
        {status && status !== 'APPROVED' && (
          <div className="mb-16">
            <span className={`status-chip ${statusClass}`}>{status}</span>
          </div>
        )}
        <div className="table-actions">
          <Link className="btn btn-navy" style={{ flex: 1 }} to={`/car/${car.carId}`}>
            View Details
          </Link>
        </div>
      </div>
    </div>
  );
}