import { useEffect, useState } from 'react';
import { getAdminAnnouncements, publishAnnouncement, deleteAnnouncement } from '../api';
import Spinner from '../components/Spinner';

export default function AdminAnnouncements() {
  const [announcements, setAnnouncements] = useState([]);
  const [loading, setLoading] = useState(true);
  const [msg, setMsg] = useState('');

  const [title, setTitle] = useState('');
  const [message, setMessage] = useState('');
  const [notifyUsers, setNotifyUsers] = useState(true);

  const load = () => {
    setLoading(true);
    getAdminAnnouncements().then((res) => setAnnouncements(res.data)).finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handlePublish = async (e) => {
    e.preventDefault();
    await publishAnnouncement({ title, message, notifyUsers });
    setMsg('Announcement published. Notifications sent to all users.');
    setTitle('');
    setMessage('');
    load();
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Announcements</h1>
      <p className="page-subtitle">Broadcast news to every user on the platform</p>
      {msg && <div className="alert alert-success">{msg}</div>}

      <div className="card" style={{ padding: 20, marginBottom: 24 }}>
        <form onSubmit={handlePublish}>
          <div className="form-group">
            <label className="label">Title</label>
            <input className="input" value={title} onChange={(e) => setTitle(e.target.value)} required />
          </div>
          <div className="form-group">
            <label className="label">Message</label>
            <textarea className="textarea" rows="3" value={message} onChange={(e) => setMessage(e.target.value)} required />
          </div>
          <label className="checkbox-label">
            <input type="checkbox" checked={notifyUsers} onChange={(e) => setNotifyUsers(e.target.checked)} />
            Send in-app notification to all users
          </label>
          <div style={{ marginTop: 12 }}>
            <button className="btn btn-orange">Publish</button>
          </div>
        </form>
      </div>

      {loading ? (
        <Spinner />
      ) : announcements.length === 0 ? (
        <div className="empty-state">No announcements yet.</div>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Date</th><th>Title</th><th>Message</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {announcements.map((a) => (
                <tr key={a.announcementId}>
                  <td>{a.createdAt}</td>
                  <td><strong>{a.title}</strong></td>
                  <td>{a.message}</td>
                  <td><button className="btn btn-danger" onClick={async () => { await deleteAnnouncement(a.announcementId); load(); }}>Delete</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}