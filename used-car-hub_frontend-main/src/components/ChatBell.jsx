import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { getChatUnread } from '../api';

export default function ChatBell() {
  const [count, setCount] = useState(0);

  useEffect(() => {
    const load = () =>
      getChatUnread()
        .then((res) => setCount(res.data.count))
        .catch(() => {});
    load();
    const timer = setInterval(load, 5000);
    return () => clearInterval(timer);
  }, []);

  return (
    <Link to="/chat" className="nav-bell" title="Messages">
      &#128172;
      {count > 0 && <span className="bell-badge">{count > 9 ? '9+' : count}</span>}
    </Link>
  );
}