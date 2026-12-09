import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { getFeaturedCars, getLatestCars, getPopularBrands, getActiveBanners, getAnnouncements } from '../api';
import CarCard from '../components/CarCard';
import Spinner from '../components/Spinner';
import { uploadUrl } from '../api/client';

export default function HomePage() {
  const [keyword, setKeyword] = useState('');
  const [featured, setFeatured] = useState([]);
  const [latest, setLatest] = useState([]);
  const [brands, setBrands] = useState([]);
  const [banners, setBanners] = useState([]);
  const [bannerIndex, setBannerIndex] = useState(0);
  const [announcements, setAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([getFeaturedCars(), getLatestCars(), getPopularBrands(), getActiveBanners(), getAnnouncements()])
      .then(([f, l, b, bn, an]) => {
        setFeatured(f.data);
        setLatest(l.data);
        setBrands(b.data);
        setBanners(bn.data);
        setAnnouncements(an.data);
      })
      .finally(() => setLoading(false));
  }, []);

  useEffect(() => {
    if (banners.length <= 1) return;
    const timer = setInterval(() => {
      setBannerIndex((i) => (i + 1) % banners.length);
    }, 4000);
    return () => clearInterval(timer);
  }, [banners.length]);

  const handleSearch = (e) => {
    e.preventDefault();
    navigate(`/cars?keyword=${encodeURIComponent(keyword)}`);
  };

  return (
    <div className="page">
      <section className="hero">
        <div className="container hero-inner">
          <h1>Find Your Dream Used Car</h1>
          <p>Thousands of verified used cars. Great deals, trusted sellers.</p>
          <form className="hero-search" onSubmit={handleSearch}>
            <input
              className="input"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="Search by brand or model, e.g. Swift"
            />
            <button className="btn btn-orange">Search</button>
          </form>
          <div className="hero-actions">
            <Link to="/cars" className="btn btn-outline">Browse All Cars</Link>
            <Link to="/register" className="btn btn-orange">Sell Your Car</Link>
          </div>
        </div>
      </section>

      <main className="main">
        <div className="container">
          {banners.length > 0 && (
            <div className="banner-carousel">
              {banners.map((b, idx) => (
                <a
                  key={b.bannerId}
                  href={b.linkUrl || '/cars'}
                  className={`banner-slide ${idx === bannerIndex ? 'banner-active' : ''}`}
                >
                  <img src={uploadUrl(b.imageUrl)} alt={b.title} />
                  <span className="banner-caption">{b.title}</span>
                </a>
              ))}
              {banners.length > 1 && (
                <div className="banner-dots">
                  {banners.map((b, idx) => (
                    <button
                      key={b.bannerId}
                      className={`dot-btn ${idx === bannerIndex ? 'dot-active' : ''}`}
                      onClick={() => setBannerIndex(idx)}
                    />
                  ))}
                </div>
              )}
            </div>
          )}

          {announcements.length > 0 && (
            <div className="announcement-strip">
              <strong>&#128227; Announcements:</strong>{' '}
              {announcements[0].title} - {announcements[0].message}
            </div>
          )}

          <h2 className="section-title">Popular Brands</h2>
          <div className="brand-chips">
            {brands.map((b) => (
              <Link key={b.brand} to={`/cars?brand=${encodeURIComponent(b.brand)}`} className="brand-chip">
                {b.brand} <span className="brand-count">{b.count}</span>
              </Link>
            ))}
            {brands.length === 0 && <span className="empty-state">No brands yet</span>}
          </div>

          <h2 className="section-title">Featured Cars</h2>
          {loading ? (
            <Spinner />
          ) : featured.length === 0 ? (
            <div className="empty-state">No featured cars yet</div>
          ) : (
            <div className="h-scroll">
              {featured.map((car) => (
                <div key={car.carId} className="h-scroll-item">
                  <CarCard car={car} />
                </div>
              ))}
            </div>
          )}

          <h2 className="section-title">Latest Listings</h2>
          {loading ? (
            <Spinner />
          ) : latest.length === 0 ? (
            <div className="empty-state">No cars listed yet. Be the first to sell!</div>
          ) : (
            <div className="grid">
              {latest.map((car) => (
                <CarCard key={car.carId} car={car} />
              ))}
            </div>
          )}
        </div>
      </main>
    </div>
  );
}