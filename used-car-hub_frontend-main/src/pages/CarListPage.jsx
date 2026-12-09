import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { searchCars, getPopularBrands } from '../api';
import CarCard from '../components/CarCard';
import Spinner from '../components/Spinner';
import Pagination from '../components/Pagination';

const emptyFilters = {
  keyword: '',
  brand: '',
  model: '',
  minPrice: '',
  maxPrice: '',
  minYear: '',
  maxYear: '',
  location: '',
  fuelType: '',
  transmission: '',
  maxKm: '',
  sort: 'newest',
};

export default function CarListPage() {
  const [params, setParams] = useSearchParams();
  const [filters, setFilters] = useState({ ...emptyFilters, keyword: params.get('keyword') || '', brand: params.get('brand') || '' });
  const [cars, setCars] = useState([]);
  const [totalPages, setTotalPages] = useState(0);
  const [page, setPage] = useState(0);
  const [brands, setBrands] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getPopularBrands().then((res) => setBrands(res.data));
  }, []);

  const load = (p = page) => {
    setLoading(true);
    const query = {};
    Object.keys(filters).forEach((key) => {
      if (filters[key]) query[key] = filters[key];
    });
    query.page = p;
    searchCars(query)
      .then((res) => {
        setCars(res.data.content);
        setTotalPages(res.data.totalPages);
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    load(0);
    setPage(0);
  }, []);

  const handleChange = (e) => setFilters({ ...filters, [e.target.name]: e.target.value });

  const handleApply = (e) => {
    e.preventDefault();
    setPage(0);
    load(0);
  };

  const handleClear = () => {
    setFilters(emptyFilters);
    setParams({});
    setPage(0);
    load(0);
  };

  const handlePage = (p) => {
    setPage(p);
    load(p);
  };

  return (
    <div className="page">
      <main className="main">
        <div className="container">
          <h1 className="page-title">Browse Used Cars</h1>
          <p className="page-subtitle">Search with filters, sort and pagination</p>

          <form className="filters filters-many" onSubmit={handleApply}>
            <div>
              <label className="label">Keyword</label>
              <input className="input" name="keyword" value={filters.keyword} onChange={handleChange} placeholder="Brand or model" />
            </div>
            <div>
              <label className="label">Brand</label>
              <select className="select" name="brand" value={filters.brand} onChange={handleChange}>
                <option value="">All Brands</option>
                {brands.map((b) => <option key={b.brand} value={b.brand}>{b.brand}</option>)}
              </select>
            </div>
            <div>
              <label className="label">Model</label>
              <input className="input" name="model" value={filters.model} onChange={handleChange} placeholder="e.g. Swift" />
            </div>
            <div>
              <label className="label">Min Price</label>
              <input className="input" type="number" name="minPrice" value={filters.minPrice} onChange={handleChange} placeholder="e.g. 200000" />
            </div>
            <div>
              <label className="label">Max Price</label>
              <input className="input" type="number" name="maxPrice" value={filters.maxPrice} onChange={handleChange} placeholder="e.g. 800000" />
            </div>
            <div>
              <label className="label">Min Year</label>
              <input className="input" type="number" name="minYear" value={filters.minYear} onChange={handleChange} placeholder="e.g. 2018" />
            </div>
            <div>
              <label className="label">Max Year</label>
              <input className="input" type="number" name="maxYear" value={filters.maxYear} onChange={handleChange} placeholder="e.g. 2024" />
            </div>
            <div>
              <label className="label">Max Mileage (km)</label>
              <input className="input" type="number" name="maxKm" value={filters.maxKm} onChange={handleChange} placeholder="e.g. 60000" />
            </div>
            <div>
              <label className="label">Fuel Type</label>
              <select className="select" name="fuelType" value={filters.fuelType} onChange={handleChange}>
                <option value="">All Fuels</option>
                <option>Petrol</option><option>Diesel</option><option>CNG</option>
                <option>Electric</option><option>Hybrid</option>
              </select>
            </div>
            <div>
              <label className="label">Transmission</label>
              <select className="select" name="transmission" value={filters.transmission} onChange={handleChange}>
                <option value="">Any</option>
                <option>Manual</option><option>Automatic</option>
              </select>
            </div>
            <div>
              <label className="label">Location</label>
              <input className="input" name="location" value={filters.location} onChange={handleChange} placeholder="e.g. Mumbai" />
            </div>
            <div>
              <label className="label">Sort By</label>
              <select className="select" name="sort" value={filters.sort} onChange={handleChange}>
                <option value="newest">Newest First</option>
                <option value="price_asc">Price: Low to High</option>
                <option value="price_desc">Price: High to Low</option>
                <option value="year_desc">Year: Newest</option>
                <option value="km_asc">Mileage: Low</option>
              </select>
            </div>
            <div className="filters-actions">
              <button className="btn btn-orange">Apply Filters</button>
              <button type="button" className="btn btn-gray" onClick={handleClear}>Clear</button>
            </div>
          </form>

          {loading ? (
            <Spinner />
          ) : cars.length === 0 ? (
            <div className="empty-state">No cars match your search.</div>
          ) : (
            <>
              <div className="grid">
                {cars.map((car) => <CarCard key={car.carId} car={car} />)}
              </div>
              <Pagination page={page} totalPages={totalPages} onPageChange={handlePage} />
            </>
          )}
        </div>
      </main>
    </div>
  );
}