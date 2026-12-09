import { useEffect, useState } from 'react';
import { getAdminTestDrives, setTestDriveStatus, getAdminEnquiries, deleteEnquiry, getAdminPurchases } from '../api';
import Spinner from '../components/Spinner';

export default function AdminTestDrives() {
  const [tab, setTab] = useState('TESTDRIVES');
  const [testDrives, setTestDrives] = useState([]);
  const [enquiries, setEnquiries] = useState([]);
  const [purchases, setPurchases] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    Promise.all([getAdminTestDrives(), getAdminEnquiries(), getAdminPurchases()])
      .then(([t, e, p]) => {
        setTestDrives(t.data);
        setEnquiries(e.data);
        setPurchases(p.data);
      })
      .finally(() => setLoading(false));
  }, []);

  const handleStatus = async (id, status) => {
    await setTestDriveStatus(id, status);
    getAdminTestDrives().then((res) => setTestDrives(res.data));
  };

  const handleDeleteEnquiry = async (id) => {
    await deleteEnquiry(id);
    getAdminEnquiries().then((res) => setEnquiries(res.data));
  };

  return (
    <div className="container">
      <h1 className="page-title">Leads Monitor</h1>
          <p className="page-subtitle">Enquiries, test-drive requests and purchases</p>

          <div className="tabs">
            <button className={`tab ${tab === 'TESTDRIVES' ? 'tab-active' : ''}`} onClick={() => setTab('TESTDRIVES')}>
              Test Drives ({testDrives.length})
            </button>
            <button className={`tab ${tab === 'ENQUIRIES' ? 'tab-active' : ''}`} onClick={() => setTab('ENQUIRIES')}>
              Enquiries ({enquiries.length})
            </button>
            <button className={`tab ${tab === 'PURCHASES' ? 'tab-active' : ''}`} onClick={() => setTab('PURCHASES')}>
              Purchases ({purchases.length})
            </button>
          </div>

          {loading ? (
            <Spinner />
          ) : tab === 'TESTDRIVES' ? (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Customer</th>
                    <th>Mobile</th>
                    <th>Car ID</th>
                    <th>Preferred</th>
                    <th>Location</th>
                    <th>Status</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {testDrives.map((td) => (
                    <tr key={td.testDriveId}>
                      <td>{td.createdAt}</td>
                      <td><strong>{td.customerName}</strong></td>
                      <td>{td.mobile}</td>
                      <td>{td.carId}</td>
                      <td>{td.preferredDate} {td.preferredTime ? `(${td.preferredTime})` : ''}</td>
                      <td>{td.location || '-'}</td>
                      <td><span className="status-chip status-pending">{td.status}</span></td>
                      <td>
                        <div className="table-actions">
                          <button className="btn btn-navy" onClick={() => handleStatus(td.testDriveId, 'CONFIRMED')}>Confirm</button>
                          <button className="btn btn-orange" onClick={() => handleStatus(td.testDriveId, 'COMPLETED')}>Complete</button>
                          <button className="btn btn-danger" onClick={() => handleStatus(td.testDriveId, 'CANCELLED')}>Cancel</button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {testDrives.length === 0 && <div className="empty-state">No test-drive requests yet.</div>}
            </div>
          ) : tab === 'ENQUIRIES' ? (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Customer</th>
                    <th>Mobile</th>
                    <th>Car ID</th>
                    <th>Remark</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {enquiries.map((enq) => (
                    <tr key={enq.enquiryId}>
                      <td>{enq.enquiryDate}</td>
                      <td><strong>{enq.customerName}</strong></td>
                      <td>{enq.mobile}</td>
                      <td>{enq.carId}</td>
                      <td>{enq.remark || '-'}</td>
                      <td><button className="btn btn-danger" onClick={() => handleDeleteEnquiry(enq.enquiryId)}>Delete</button></td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {enquiries.length === 0 && <div className="empty-state">No enquiries yet.</div>}
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Date</th>
                    <th>Car</th>
                    <th>Customer</th>
                    <th>Mobile</th>
                    <th>Price</th>
                  </tr>
                </thead>
                <tbody>
                  {purchases.map((p) => (
                    <tr key={p.purchaseId}>
                      <td>{p.purchaseId}</td>
                      <td>{p.purchaseDate}</td>
                      <td><strong>{p.carName}</strong></td>
                      <td>{p.customerName}</td>
                      <td>{p.mobile}</td>
                      <td><strong style={{ color: 'var(--orange)' }}>&#8377; {p.price}</strong></td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {purchases.length === 0 && <div className="empty-state">No purchases yet.</div>}
            </div>
          )}
        </div>
  );
}