import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getCarById } from '../api';
import { carImageUrl } from '../api/client';
import Spinner from '../components/Spinner';

const COMPARE_KEY = 'usedcar-compare';

export default function ComparePage() {
  const [cars, setCars] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    const ids = JSON.parse(localStorage.getItem(COMPARE_KEY) || '[]');
    if (ids.length === 0) {
      setCars([]);
      setLoading(false);
      return;
    }
    setLoading(true);
    Promise.all(ids.map((id) => getCarById(id).then((r) => r.data.car)))
      .then(setCars)
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const remove = (carId) => {
    const ids = JSON.parse(localStorage.getItem(COMPARE_KEY) || '[]');
    localStorage.setItem(COMPARE_KEY, JSON.stringify(ids.filter((i) => i !== carId)));
    load();
  };

  const clearAll = () => {
    localStorage.setItem(COMPARE_KEY, '[]');
    load();
  };

  const rows = [
    ['Brand & Model', (c) => `${c.brand} ${c.model}`],
    ['Price', (c) => `Rs ${c.price}`],
    ['Year', (c) => c.mfgYear],
    ['Kilometers', (c) => `${c.kilometers} km`],
    ['Fuel Type', (c) => c.fuleType],
    ['Transmission', (c) => c.transmission || '-'],
    ['Colour', (c) => c.colour],
    ['Condition', (c) => c.condition || '-'],
    ['Location', (c) => c.location || '-'],
    ['Views', (c) => c.views],
  ];

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <h1 className="page-title">Compare Cars</h1>
        <button className="btn btn-gray" onClick={clearAll}>Clear All</button>
      </div>
      <p className="page-subtitle">Up to 4 cars side by side</p>

      {loading ? (
        <Spinner />
      ) : cars.length === 0 ? (
        <div className="empty-state">
          No cars in comparison.
          <br />
          <Link to="/cars" className="btn btn-orange mt-16">Browse Cars</Link>
        </div>
      ) : (
        <div className="table-wrap">
          <table className="compare-table">
            <thead>
              <tr>
                <th></th>
                {cars.map((car) => (
                  <th key={car.carId}>
                    {carImageUrl(car) ? (
                      <img className="table-img" src={carImageUrl(car)} alt="" />
                    ) : (
                      <div className="table-img center" style={{ display: 'flex', alignItems: 'center', justifyContent: 'center' }}>&#128663;</div>
                    )}
                    <div>{car.brand} {car.model}</div>
                    <button className="btn btn-danger" style={{ marginTop: 8 }} onClick={() => remove(car.carId)}>Remove</button>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {rows.map(([label, fn]) => (
                <tr key={label}>
                  <td><strong>{label}</strong></td>
                  {cars.map((car) => <td key={car.carId}>{fn(car)}</td>)}
                </tr>
              ))}
              <tr>
                <td><strong>Details</strong></td>
                {cars.map((car) => (
                  <td key={car.carId}>
                    <Link className="btn btn-navy" to={`/car/${car.carId}`}>View</Link>
                  </td>
                ))}
              </tr>
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}