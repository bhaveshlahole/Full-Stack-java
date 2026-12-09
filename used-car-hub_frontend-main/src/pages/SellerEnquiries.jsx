import { useEffect, useState } from 'react';
import { getMyEnquiries, getMyTestDrives, getMyPurchases } from '../api';
import Spinner from '../components/Spinner';

export default function SellerEnquiries() {
  const [enquiries, setEnquiries] = useState([]);
  const [testDrives, setTestDrives] = useState([]);
  const [purchases, setPurchases] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    Promise.all([getMyEnquiries(), getMyTestDrives(), getMyPurchases()])
      .then(([e, t, p]) => {
        setEnquiries(e.data);
        setTestDrives(t.data);
        setPurchases(p.data);
      })
      .finally(() => setLoading(false));
  }, []);

  return (
    <div>
      <h1 className="page-title">Enquiries & Leads</h1>
      <p className="page-subtitle">Enquiries, test-drive requests and purchases for your cars</p>

      {loading ? (
        <Spinner />
      ) : (
        <>
          <h3 style={{ color: 'var(--navy)', margin: '20px 0 12px' }}>Enquiries ({enquiries.length})</h3>
          {enquiries.length === 0 ? (
            <div className="empty-state">No enquiries yet.</div>
          ) : (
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
                      <td>#{enq.carId}</td>
                      <td>{enq.remark || '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <h3 style={{ color: 'var(--navy)', margin: '20px 0 12px' }}>Test Drive Requests ({testDrives.length})</h3>
          {testDrives.length === 0 ? (
            <div className="empty-state">No test-drive requests yet.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Date</th><th>Customer</th><th>Mobile</th><th>Car ID</th><th>Preferred</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {testDrives.map((td) => (
                    <tr key={td.testDriveId}>
                      <td>{td.createdAt}</td>
                      <td><strong>{td.customerName}</strong></td>
                      <td>{td.mobile}</td>
                      <td>#{td.carId}</td>
                      <td>{td.preferredDate} {td.preferredTime}</td>
                      <td><span className="status-chip status-pending">{td.status || 'PENDING'}</span></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          <h3 style={{ color: 'var(--navy)', margin: '20px 0 12px' }}>Purchases ({purchases.length})</h3>
          {purchases.length === 0 ? (
            <div className="empty-state">No purchases yet.</div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>Date</th><th>Car</th><th>Customer</th><th>Mobile</th><th>Price</th></tr>
                </thead>
                <tbody>
                  {purchases.map((p) => (
                    <tr key={p.purchaseId}>
                      <td>{p.purchaseDate}</td>
                      <td><strong>{p.carName}</strong></td>
                      <td>{p.customerName}</td>
                      <td>{p.mobile}</td>
                      <td style={{ color: 'var(--orange)', fontWeight: 700 }}>Rs {p.price}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </>
      )}
    </div>
  );
}