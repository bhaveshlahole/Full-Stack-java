import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getAdminStats } from '../api';
import Spinner from '../components/Spinner';

export default function AdminDashboard() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getAdminStats()
      .then((res) => setStats(res.data))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <Spinner />;

  const cards = [
    { label: 'Total Users', value: stats.totalUsers },
    { label: 'Sellers', value: stats.totalSellers },
    { label: 'Customers', value: stats.totalCustomers },
    { label: 'Active Listings', value: stats.activeListings },
    { label: 'Pending Approval', value: stats.pendingListings },
    { label: 'Sold Cars', value: stats.soldCars },
    { label: 'Enquiries', value: stats.totalEnquiries },
    { label: 'Test Drives', value: stats.totalTestDrives },
    { label: 'Purchases', value: stats.totalPurchases },
  ];

  const maxBrand = Math.max(1, ...stats.popularBrands.map((b) => b.count));

  return (
    <div className="container">
      <h1 className="page-title">Admin Dashboard</h1>
          <p className="page-subtitle">Overview and analytics</p>

          <div className="stat-cards">
            {cards.map((c) => (
              <div className="stat-card" key={c.label}>
                <div className="stat-value">{c.value}</div>
                <div className="stat-label">{c.label}</div>
              </div>
            ))}
          </div>

          <div className="admin-panels">
            <div className="card" style={{ padding: 24, flex: 1 }}>
              <h2 className="section-title" style={{ marginTop: 0 }}>Popular Brands</h2>
              {stats.popularBrands.length === 0 ? (
                <div className="empty-state">No data yet</div>
              ) : (
                stats.popularBrands.map((b) => (
                  <div key={b.brand} className="brand-bar-row">
                    <span style={{ minWidth: 140 }}>{b.brand}</span>
                    <div className="brand-bar-track">
                      <div className="brand-bar-fill" style={{ width: `${(b.count / maxBrand) * 100}%` }}></div>
                    </div>
                    <strong>{b.count}</strong>
                  </div>
                ))
              )}
            </div>

            <div className="card" style={{ padding: 24, flex: 1 }}>
              <h2 className="section-title" style={{ marginTop: 0 }}>Revenue</h2>
              <div className="stat-value" style={{ fontSize: 32, color: 'var(--orange)' }}>
                &#8377; {stats.revenue.toLocaleString('en-IN')}
              </div>
              <div className="stat-label mb-16">From {stats.totalPurchases} purchases</div>
              <div className="table-actions" style={{ flexDirection: 'column', alignItems: 'stretch' }}>
                <Link to="/admin/moderation" className="btn btn-orange">Review Listings</Link>
                <Link to="/admin/users" className="btn btn-navy">Manage Users</Link>
                <Link to="/admin/testdrives" className="btn btn-gray">Test Drives</Link>
              </div>
            </div>
          </div>
        </div>
  );
}