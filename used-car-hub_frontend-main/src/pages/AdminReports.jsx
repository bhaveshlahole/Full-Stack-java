import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getAdminReports, setReportStatus } from '../api';
import Spinner from '../components/Spinner';

export default function AdminReports() {
  const [reports, setReports] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('');

  const load = () => {
    setLoading(true);
    getAdminReports(filter || undefined)
      .then((res) => setReports(res.data))
      .finally(() => setLoading(false));
  };

  useEffect(load, [filter]);

  const handleStatus = async (id, status) => {
    await setReportStatus(id, status);
    load();
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Reports</h1>
      <p className="page-subtitle">User-submitted reports for cars and sellers</p>

      <div className="filter-row">
        {['', 'PENDING', 'REVIEWED', 'DISMISSED'].map((s) => (
          <button key={s || 'all'} className={`btn ${filter === s ? 'btn-orange' : 'btn-gray'}`} onClick={() => setFilter(s)}>
            {s || 'ALL'}
          </button>
        ))}
      </div>

      {loading ? (
        <Spinner />
      ) : reports.length === 0 ? (
        <div className="empty-state">No reports found.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Date</th><th>Reported By</th><th>Subject</th><th>Reason</th><th>Status</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {reports.map((r) => (
                <tr key={r.reportId}>
                  <td>{r.createdAt}</td>
                  <td>{r.reporterName}</td>
                  <td>
                    {r.carTitle ? (
                      <Link to={`/car/${r.carId}`}>{r.carTitle}</Link>
                    ) : (
                      <span>{r.reportedUserName || 'Unknown'}</span>
                    )}
                  </td>
                  <td>{r.reason}</td>
                  <td><span className={`status-chip ${r.status === 'PENDING' ? 'status-pending' : r.status === 'DISMISSED' ? 'status-paused' : 'status-available'}`}>{r.status}</span></td>
                  <td>
                    <div className="table-actions">
                      <button className="btn btn-gray" onClick={() => handleStatus(r.reportId, 'REVIEWED')} disabled={r.status === 'REVIEWED'}>Mark Reviewed</button>
                      <button className="btn btn-gray" onClick={() => handleStatus(r.reportId, 'DISMISSED')} disabled={r.status === 'DISMISSED'}>Dismiss</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}