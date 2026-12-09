import { useEffect, useState } from 'react';
import { getPendingVerifications, verifySeller } from '../api';
import { IMAGE_BASE } from '../api/client';
import Spinner from '../components/Spinner';

export default function AdminVerifications() {
  const [sellers, setSellers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');

  const load = () => {
    setLoading(true);
    getPendingVerifications().then((res) => setSellers(res.data)).finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleVerify = async (id) => {
    await verifySeller(id);
    setMsg('Seller verified. They have been notified.');
    load();
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Seller Verifications</h1>
      <p className="page-subtitle">Approve sellers who uploaded their documents</p>
      {msg && <div className="alert alert-success">{msg}</div>}

      {loading ? (
        <Spinner />
      ) : sellers.length === 0 ? (
        <div className="empty-state">No pending verifications. Sellers who upload documents will appear here.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Seller</th><th>Email</th><th>Phone</th><th>Document</th><th>Joined</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {sellers.map((s) => (
                <tr key={s.userId}>
                  <td><strong>{s.name}</strong></td>
                  <td>{s.email}</td>
                  <td>{s.phone}</td>
                  <td>
                    {s.documentImage ? (
                      <a href={IMAGE_BASE + s.documentImage.replace('/uploads/', '')} target="_blank" rel="noreferrer" className="btn btn-navy">View</a>
                    ) : (
                      <span className="badge">No doc</span>
                    )}
                  </td>
                  <td>{s.createdAt}</td>
                  <td><button className="btn btn-orange" onClick={() => handleVerify(s.userId)}>Verify Seller</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}