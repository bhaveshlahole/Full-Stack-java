import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getFavorites, removeFavorite } from '../api';
import CarCard from '../components/CarCard';
import Spinner from '../components/Spinner';

export default function FavoritesPage() {
  const [cars, setCars] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    getFavorites()
      .then((res) => setCars(res.data))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleRemove = async (carId) => {
    await removeFavorite(carId);
    load();
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">My Favorites</h1>
      <p className="page-subtitle">Cars you have saved</p>
      {loading ? (
        <Spinner />
      ) : cars.length === 0 ? (
        <div className="empty-state">
          No favorite cars yet.
          <br />
          <Link to="/cars" className="btn btn-orange mt-16">Browse Cars</Link>
        </div>
      ) : (
        <div className="grid">
          {cars.map((car) => (
            <div key={car.carId}>
              <CarCard car={car} />
              <button className="btn btn-danger btn-block" style={{ marginTop: 8 }} onClick={() => handleRemove(car.carId)}>
                Remove from Favorites
              </button>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}