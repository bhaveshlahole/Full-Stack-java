import { useEffect, useState } from 'react';
import { getAdminUsers, setUserStatus } from '../api';
import Spinner from '../components/Spinner';

export default function AdminUsers() {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);

  const load = () => {
    setLoading(true);
    getAdminUsers()
      .then((res) => setUsers(res.data))
      .finally(() => setLoading(false));
  };

  useEffect(load, []);

  const handleStatus = async (user) => {
    const next = user.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    if (!window.confirm(`${next === 'SUSPENDED' ? 'Suspend' : 'Activate'} ${user.name}?`)) return;
    await setUserStatus(user.userId, next);
    load();
  };

  const roleClass = (role) =>
    role === 'ADMIN' ? 'status-available' : role === 'SELLER' ? 'status-pending' : 'status-sold';

  return (
    <div className="container">
      <h1 className="page-title">Manage Users</h1>
          <p className="page-subtitle">View all users and suspend or activate accounts</p>

          {loading ? (
            <Spinner />
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Mobile</th>
                    <th>Role</th>
                    <th>Status</th>
                    <th>Joined</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {users.map((user) => (
                    <tr key={user.userId}>
                      <td><strong>{user.name}</strong></td>
                      <td>{user.email}</td>
                      <td>{user.phone}</td>
                      <td><span className={`status-chip ${roleClass(user.role)}`}>{user.role}</span></td>
                      <td>
                        <span className={`status-chip ${user.status === 'ACTIVE' ? 'status-available' : 'status-sold'}`}>
                          {user.status}
                        </span>
                      </td>
                      <td>{user.createdAt}</td>
                      <td>
                        {user.role !== 'ADMIN' && (
                          <button
                            className={`btn ${user.status === 'ACTIVE' ? 'btn-danger' : 'btn-navy'}`}
                            onClick={() => handleStatus(user)}
                          >
                            {user.status === 'ACTIVE' ? 'Suspend' : 'Activate'}
                          </button>
                        )}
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