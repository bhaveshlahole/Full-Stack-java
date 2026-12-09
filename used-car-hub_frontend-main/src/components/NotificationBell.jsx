import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';
import { getNotifications, getUnreadCount, markAllRead } from '../api';

export default function NotificationBell() {
  const [open, setOpen] = useState(false);
  const [notifications, setNotifications] = useState([]);
  const [unread, setUnread] = useState(0);
  const ref = useRef(null);
  const { user } = useAuth();

  const load = () => {
    if (!user) return;
    getNotifications().then((res) => setNotifications(res.data));
    getUnreadCount().then((res) => setUnread(res.data.count));
  };

  useEffect(() => {
    load();
    const interval = setInterval(load, 30000);
    return () => clearInterval(interval);
  }, [user]);

  useEffect(() => {
    const handleClick = (e) => {
      if (ref.current && !ref.current.contains(e.target)) setOpen(false);
    };
    document.addEventListener('mousedown', handleClick);
    return () => document.removeEventListener('mousedown', handleClick);
  }, []);

  const handleMarkAll = async () => {
    await markAllRead();
    setUnread(0);
    load();
  };

  return (
    <div className="bell-wrap" ref={ref}>
      <button className="btn btn-gray bell-btn" onClick={() => setOpen(!open)}>
        &#128276;
        {unread > 0 && <span className="bell-count">{unread}</span>}
      </button>
      {open && (
        <div className="bell-dropdown">
          <div className="bell-header">
            <strong>Notifications</strong>
            <button className="link-btn" onClick={handleMarkAll}>
              Mark all read
            </button>
          </div>
          <div className="bell-list">
            {notifications.length === 0 && (
              <div className="bell-empty">No notifications yet</div>
            )}
            {notifications.map((n) => (
              <div key={n.notificationId} className={`bell-item ${n.read ? '' : 'unread'}`}>
                <div className="bell-msg">{n.message}</div>
                <div className="bell-date">{n.createdAt}</div>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}