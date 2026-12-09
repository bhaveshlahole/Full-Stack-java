import { useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { getChatThreads, getConversation, sendChat, markChatRead } from '../api';
import Spinner from '../components/Spinner';
import { useAuth } from '../auth/AuthContext';

export default function ChatPage() {
  const { user } = useAuth();
  const [threads, setThreads] = useState([]);
  const [active, setActive] = useState(null);
  const [messages, setMessages] = useState([]);
  const [text, setText] = useState('');
  const [loading, setLoading] = useState(true);
  const [params] = useSearchParams();
  const bottomRef = useRef(null);

  const loadThreads = () => {
    getChatThreads()
      .then((res) => {
        setThreads(res.data);
        const target = params.get('user') ? Number(params.get('user')) : null;
        const carParam = params.get('carId') ? Number(params.get('carId')) : null;
        if (target) {
          const found = res.data.find((t) => t.otherUserId === target && (carParam === null || t.carId === carParam));
          if (found) {
            setActive(found);
          } else {
            setActive({ otherUserId: target, otherName: 'Seller', carId: carParam, lastMessage: '', unread: 0 });
          }
        }
      })
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadThreads();
    const timer = setInterval(loadThreads, 5000);
    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    if (!active) return;
    getConversation(active.otherUserId, active.carId).then((res) => setMessages(res.data));
    markChatRead({ otherUserId: active.otherUserId, carId: active.carId }).then(() => loadThreads());
    const timer = setInterval(() => {
      getConversation(active.otherUserId, active.carId).then((res) => setMessages(res.data));
    }, 5000);
    return () => clearInterval(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [active]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages]);

  const handleSend = async (e) => {
    e.preventDefault();
    if (!text.trim()) return;
    await sendChat({
      receiverId: active.otherUserId,
      carId: active.carId || null,
      message: text.trim(),
    });
    setText('');
    const res = await getConversation(active.otherUserId, active.carId);
    setMessages(res.data);
  };

  return (
    <div className="container" style={{ paddingTop: 28 }}>
      <h1 className="page-title">Messages</h1>
      <p className="page-subtitle">Chat with sellers and buyers in real time</p>
      {loading ? (
        <Spinner />
      ) : (
        <div className="chat-layout">
          <div className="chat-threads">
            <h3>Conversations</h3>
            {threads.length === 0 && (
              <p className="empty-state" style={{ padding: 16 }}>
                No conversations yet. Open a car and click &quot;Chat with Seller&quot;.
              </p>
            )}
            {threads.map((t) => (
              <button
                key={t.otherUserId + '-' + (t.carId || 0)}
                className={`chat-thread ${active?.otherUserId === t.otherUserId && active?.carId === t.carId ? 'active' : ''}`}
                onClick={() => setActive(t)}
              >
                <div className="chat-thread-name">
                  <strong>{t.otherName}</strong>
                  {t.carId && <span className="badge">car #{t.carId}</span>}
                  {t.unread > 0 && <span className="badge badge-orange">{t.unread} new</span>}
                </div>
                <div className="chat-thread-last">{t.lastMessage}</div>
              </button>
            ))}
          </div>
          <div className="chat-conversation">
            {!active ? (
              <div className="empty-state">Select a conversation to start chatting</div>
            ) : (
              <>
                <div className="chat-header">
                  <strong>{active.otherName}</strong>
                  {active.carId && <span className="badge">about car #{active.carId}</span>}
                </div>
                <div className="chat-messages">
                  {messages.map((m) => (
                    <div
                      key={m.messageId}
                      className={`chat-bubble ${m.senderId === user.userId ? 'mine' : 'theirs'}`}
                    >
                      <div>{m.message}</div>
                      <div className="chat-time">
                        {new Date(m.createdAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </div>
                    </div>
                  ))}
                  <div ref={bottomRef} />
                </div>
                <form className="chat-input" onSubmit={handleSend}>
                  <input
                    type="text"
                    placeholder="Type a message..."
                    value={text}
                    onChange={(e) => setText(e.target.value)}
                  />
                  <button className="btn btn-orange" type="submit">Send</button>
                </form>
              </>
            )}
          </div>
        </div>
      )}
    </div>
  );
}